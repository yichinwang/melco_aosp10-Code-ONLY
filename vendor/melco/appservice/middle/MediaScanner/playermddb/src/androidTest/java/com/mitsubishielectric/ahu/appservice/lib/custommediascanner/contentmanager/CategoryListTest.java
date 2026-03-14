/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.icu.text.Collator;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import android.util.Pair;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

/**
 * Created by c2465 on 2018/07/18.
 */
public class CategoryListTest {
    private ContentManagerImpl  mContentManager;
    private Locale mLocale = new Locale("en", "US");
    private Context mContext = InstrumentationRegistry.getTargetContext();
    private String mVolumeId = "VOLUME1";
    private String mMountPath = "/Storage/Volume1";
    private StorageVolumeInfo.Id mStorageVolumeId = new StorageVolumeInfo.Id(mVolumeId);

    private List<FolderFileContent> allFolderFileEntities = new ArrayList<FolderFileContent>() {
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-1.mp3", 1234567, 100, "/File0-0-1.mp3", mMountPath)); // 2
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-2.mp3", 1234567, 100, "/File0-0-2.mp3", mMountPath)); // 3
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-3.mp3", 1234567, 100, "/File0-0-3.mp3", mMountPath)); // 4
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-4.mp3", 1234567, 100, "/File0-0-4.mp3", mMountPath)); // 5
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1", 1234567, 0, "/Folder1", mMountPath)); // 6
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2", 1234567, 0, "/Folder2", mMountPath)); // 7
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder3", 1234567, 0, "/Folder3", mMountPath)); // 8
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-1", 1234567, 0, "/Folder1/Folder1-1", mMountPath + "/Folder1")); // 9
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-2", 1234567, 0, "/Folder1/Folder1-2", mMountPath + "/Folder1")); // 10
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-1.mp3", 1234567, 100, "/Folder1/Folder1-1/File1-1-1.mp3", mMountPath + "/Folder1/Folder1-1")); // 11
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-2.mp3", 1234567, 100, "/Folder1/Folder1-1/File1-1-2.mp3", mMountPath + "/Folder1/Folder1-1")); // 12
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-1.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-1.mp3", mMountPath + "/Folder1/Folder1-2")); // 13
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-2.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-2.mp3", mMountPath + "/Folder1/Folder1-2")); // 14
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-3.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-3.mp3", mMountPath + "/Folder1/Folder1-2")); // 15
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-1.mp3", 1234567, 100, "/Folder2/File2-0-1.mp3", mMountPath + "/Folder2")); // 16
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-2.mp3", 1234567, 100, "/Folder2/File2-0-2.mp3", mMountPath + "/Folder2")); // 17
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2-1", 1234567, 0, "/Folder2/Folder2-1", mMountPath + "/Folder2")); // 18
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-1.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-1.mp3", mMountPath + "/Folder2/Folder2-1")); // 19
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-2.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-2.mp3", mMountPath + "/Folder2/Folder2-1")); // 20
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-3.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-3.mp3", mMountPath + "/Folder2/Folder2-1")); // 21
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-1.mp3", 1234567, 100, "/Folder3/File3-0-1.mp3", mMountPath + "/Folder3")); // 22
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-2.mp3", 1234567, 100, "/Folder3/File3-0-2.mp3", mMountPath + "/Folder3")); // 23
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-3.mp3", 1234567, 100, "/Folder3/File3-0-3.mp3", mMountPath + "/Folder3")); // 24
        }
    };

    private List<FolderFileContent> rootFolderEntities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(0)); // 2
            add(allFolderFileEntities.get(1)); // 3
            add(allFolderFileEntities.get(2)); // 4
            add(allFolderFileEntities.get(3)); // 5
            add(allFolderFileEntities.get(22)); // 6
            add(allFolderFileEntities.get(4)); // 7
            add(allFolderFileEntities.get(5)); // 8
        }
    };

    private List<FolderFileContent> folder1Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(6)); // 9
            add(allFolderFileEntities.get(7)); // 10
        }
    };

    private List<FolderFileContent> folder11Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(8)); // 11
            add(allFolderFileEntities.get(9)); // 12
        }
    };
    private List<FolderFileContent> folder12Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(10)); // 13
            add(allFolderFileEntities.get(11)); // 14
            add(allFolderFileEntities.get(12)); // 15
        }
    };
    private List<FolderFileContent> folder2Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(13)); // 16
            add(allFolderFileEntities.get(14)); // 17
            add(allFolderFileEntities.get(15)); // 18
        }
    };
    private List<FolderFileContent> folder21Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(16)); // 19
            add(allFolderFileEntities.get(17)); // 20
            add(allFolderFileEntities.get(18)); // 21
        }
    };
    private List<FolderFileContent> folder3Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(19)); // 22
            add(allFolderFileEntities.get(20)); // 23
            add(allFolderFileEntities.get(21)); // 24
        }
    };
    private List<MetaDataContent> metaDataContents = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("Track0-0-1") .trackNumber(1).albumName("Album1").artistName("Artist1").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Track0-0-2") .trackNumber(2).albumName("Album1").artistName("Artist1").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Track0-0-3") .trackNumber(3).albumName("Album1").artistName("Artist1").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(5)).trackName("File0-0-4")  .trackNumber(0).albumName("").artistName("").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("Track1-1-1").trackNumber(0).albumName("Album2").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("Track1-1-2").trackNumber(2).albumName("Album2").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("Track1-2-1").trackNumber(1).albumName("Album3").artistName("Artist2").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName("Track1-2-2").trackNumber(2).albumName("Album3").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Track1-2-3").trackNumber(3).albumName("").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("Track2-0-1").trackNumber(1).albumName("Album4").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(17)).trackName("Track2-0-2").trackNumber(2).albumName("Album4").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName("Track2-1-1").trackNumber(1).albumName("Album5").artistName("Artist3").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(20)).trackName("Track2-1-2").trackNumber(2).albumName("Album5").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(21)).trackName("Track2-1-3").trackNumber(3).albumName("Album5").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(22)).trackName("Track3-0-1").trackNumber(1).albumName("Album6").artistName("Artist4").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(23)).trackName("Track3-0-2").trackNumber(2).albumName("Album6").artistName("Artist4").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(24)).trackName("Track3-0-3").trackNumber(3).albumName("Album6").artistName("Artist4").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
        }
    };

    private List<Pair<String, List<Long>>> mPlaylistContent = new ArrayList<Pair<String, List<Long>>>() {
        {
            add(new Pair<String, List<Long>>("playlist_m3u8_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_invalid_header", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<String, List<Long>>("playlist_m3u8_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_charset_utf16be", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_charset_utf16le", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_invalid_header", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_m3u_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<String, List<Long>>("playlist_m3u_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_charset_utf16be", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_charset_utf16le", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_invalid_header", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_pls_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<String, List<Long>>("playlist_rmp_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_rmp_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<String, List<Long>>("playlist_rmp_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<String, List<Long>>("playlist_wpl_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<String, List<Long>>("playlist_wpl_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
        }
    };

    // StorageVolumeDatabase Factory
    private @NonNull
    StorageVolumeDatabase.Factory mStorageVolumeDatabaseFactory = new StorageVolumeDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public StorageVolumeDatabase createDatabase(String name) {
            StorageVolumeDatabase database  = new StorageVolumeDatabase(mContext, mLocale,null);
            return database;
        }
    };

    // MediaContentDatabase Factory
    private @NonNull
    MediaContentDatabase.Factory mMediaContentDatabaseFactory = new MediaContentDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public MediaContentDatabase createDatabase(String name) {
            MediaContentDatabase  database  = new MediaContentDatabase(mContext,mLocale,null);
            return database;
        }
        @Override
        public void closeDataBase(MediaContentDatabase db) {
            db.close();
        }
    };

    @Before
    public void setUp() throws Exception {
        mContentManager = new ContentManagerImpl();
        mContentManager.setDatabaseFactory(mStorageVolumeDatabaseFactory);
        mContentManager.setMediaContentDatabaseFactory(mMediaContentDatabaseFactory);
        mContentManager.start(mContext, mLocale);

        mContentManager.addVolume(mVolumeId, "Volume1", MediaKind.USB, mMountPath, "", "");

        mContentManager.updateScanStatus(mVolumeId, ScanStatus.FOLDEFFILE);
        mContentManager.addFolderFileContents(mVolumeId, rootFolderEntities, false);
        mContentManager.addFolderFileContents(mVolumeId, folder1Entities, false);
        mContentManager.addFolderFileContents(mVolumeId, folder11Entities, false);
        mContentManager.addFolderFileContents(mVolumeId, folder12Entities, false);
        mContentManager.addFolderFileContents(mVolumeId, folder2Entities, false);
        mContentManager.addFolderFileContents(mVolumeId, folder21Entities, false);
        mContentManager.addFolderFileContents(mVolumeId, folder3Entities, false);

        mContentManager.updateScanStatus(mVolumeId, ScanStatus.METADATA);

        List<FilePath> filePaths = mContentManager.findFilePathsForMetaDataScan(mVolumeId, 0, 17);
        for (FilePath filePath : filePaths) {
            Path path = Paths.get(filePath.getPath());
            String fileName = path.getFileName().toString();
            String fileNameNoSuffix = fileName.substring(0,fileName.lastIndexOf('.'));
            String fileNameNoPrefix = fileNameNoSuffix.replace("File", "");
            for (MetaDataContent metaDataContent : metaDataContents) {
                String track = metaDataContent.getTrackName().replace("Track", "").replace("File", "");
                if (track.equals(fileNameNoPrefix)) {
                    metaDataContent.setFolderFileListItemId(filePath.getId());
                }
            }
        }

        mContentManager.addMetaDataContents(mVolumeId, metaDataContents);
        long fileId = 0;
        for (Pair<String, List<Long>> pair :  mPlaylistContent) {

            mContentManager.addPlaylistContent(mVolumeId, pair.first, pair.second,fileId++,DiffScanStatus.NEW);
        }

        mContentManager.updateScanStatus(mVolumeId, ScanStatus.COMPLETE);
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void findCategoryListItemNum_Album_001() throws Exception {
        int expectedAlbumNum = 8;

        int albumNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);

        assertThat(albumNum, is(expectedAlbumNum));
    }

    @Test
    public void findCategoryListItemNum_Artist_001() throws Exception {
        List<String> artistNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            artistNames.add(metaDataContent.getArtistName());
        }
        List<String> artistNamesNoDuplicate = new ArrayList<>(new HashSet<String>(artistNames));
        Collections.sort(artistNamesNoDuplicate);

        int artistNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);

        assertThat(artistNum, is(artistNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_Genre_001() throws Exception {
        List<String> genreNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            genreNames.add(metaDataContent.getGenreName());
        }
        List<String> genreNamesNoDuplicate = new ArrayList<>(new HashSet<String>(genreNames));
        Collections.sort(genreNamesNoDuplicate);

        int genreNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);

        assertThat(genreNum, is(genreNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_Playlist_001() throws Exception {
        List<String> genreNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            genreNames.add(metaDataContent.getGenreName());
        }
        List<String> genreNamesNoDuplicate = new ArrayList<>(new HashSet<String>(genreNames));
        Collections.sort(genreNamesNoDuplicate);

        int genreNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);

        assertThat(genreNum, is(mPlaylistContent.size()));
    }

    @Test
    public void findCategoryListItemNum_Track_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            trackNames.add(metaDataContent.getTrackName());
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);

        assertThat(trackNum, is(trackNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_AlbumInArtist_001() throws Exception {
        List<String> albumNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getArtistName().equals("Artist2")) {
                albumNames.add(metaDataContent.getAlbumName());
            }
        }
        List<String> albumNamesNoDuplicate = new ArrayList<>(new HashSet<String>(albumNames));
        Collections.sort(albumNamesNoDuplicate);

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        int albumNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM);

        assertThat(albumNum, is(albumNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_TrackInAlbum_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getAlbumName().equals("Album2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.SONG);

        assertThat(trackNum, is(trackNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_TrackInAlbumInArtist_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getArtistName().equals("Artist2") && metaDataContent.getAlbumName().equals("Album2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(0).getId(), CategoryKind.SONG);

        assertThat(trackNum, is(trackNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_TrackInArtist_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getArtistName().equals("Artist2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, artists.get(1).getId(), CategoryKind.SONG);

        assertThat(trackNum, is(trackNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_TrackInGenre_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getGenreName().equals("Genre2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG);

        assertThat(trackNum, is(trackNamesNoDuplicate.size()));
    }

    @Test
    public void findCategoryListItemNum_TrackInPlaylist_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getGenreName().equals("Genre2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, mPlaylistContent.size());
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG);

        assertThat(trackNum, is(mPlaylistContent.get(1).second.size()));
    }

    @Test(expected=NullPointerException.class)
    public void findCategoryListItemNum_Error_001() throws Exception {
        int albumNum = mContentManager.findCategoryListItemNum(null, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
    }

    @Test(expected=NullPointerException.class)
    public void findCategoryListItemNum_Error_002() throws Exception {
        int albumNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, null, CategoryKind.ALBUM);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_003() throws Exception {
        int albumNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.UNKNOWN);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_004() throws Exception {
        int albumNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.COMPOSER);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_005() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.GENRE, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_006() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.PLAYLIST, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_007() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.COMPOSER, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_008() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.UNKNOWN, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_009() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.ALBUM);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_010() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.ARTIST);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_011() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.GENRE);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_012() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.PLAYLIST);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_013() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.COMPOSER);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_014() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, albums.get(1).getId(), CategoryKind.UNKNOWN);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_051() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.ALBUM);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_052() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.ARTIST);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_053() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.PLAYLIST);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_054() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.COMPOSER);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_055() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, genres.get(1).getId(), CategoryKind.UNKNOWN);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_061() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.ALBUM);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_062() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.ARTIST);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_063() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.GENRE);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_064() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.COMPOSER);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItemNum_Error_065() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        int trackNum = mContentManager.findCategoryListItemNum(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.UNKNOWN);
    }

    @Test
    public void findCategoryListItem_Album_001() throws Exception {
        List<String> expectedAlbumNames = new ArrayList<>();
        Collections.addAll(expectedAlbumNames, "Album1", "Album2", "Album3", "Album4", "Album5", "Album6", "", "");

        int num = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, num);

        List<String> actualAlbumNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualAlbumNames.add(categoryListItem.getTitle());
        }
        assertThat(actualAlbumNames, is(equalTo(expectedAlbumNames)));
    }

    @Test
    public void findCategoryListItem_Album_002() throws Exception {
        List<String> expectedAlbumNames = new ArrayList<>();
        Collections.addAll(expectedAlbumNames, "Album3", "Album4", "Album5");

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 3, 3);

        List<String> actualAlbumNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualAlbumNames.add(categoryListItem.getTitle());
        }
        assertThat(actualAlbumNames, is(equalTo(expectedAlbumNames)));
    }

    @Test
    public void findCategoryListItem_Artist_001() throws Exception {
        List<String> artistNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            artistNames.add(metaDataContent.getArtistName());
        }
        List<String> artistNamesNoDuplicate = new ArrayList<>(new HashSet<String>(artistNames));
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(artistNamesNoDuplicate, coll);
        if (artistNamesNoDuplicate.remove("")) {
            artistNamesNoDuplicate.add("");
        }

        int num = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, num);

        List<String> actualArtistNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualArtistNames.add(categoryListItem.getTitle());
        }
        assertThat(actualArtistNames, is(equalTo(artistNamesNoDuplicate)));
    }

    @Test
    public void findCategoryListItem_Artist_002() throws Exception {
        List<String> expectedArtistNames = new ArrayList<>();
        Collections.addAll(expectedArtistNames, "Artist3");

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 3, 1);

        List<String> actualArtistNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualArtistNames.add(categoryListItem.getTitle());
        }
        assertThat(actualArtistNames, is(equalTo(expectedArtistNames)));
    }

    @Test
    public void findCategoryListItem_Genre_001() throws Exception {
        List<String> genreNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            genreNames.add(metaDataContent.getGenreName());
        }
        List<String> genreNamesNoDuplicate = new ArrayList<>(new HashSet<String>(genreNames));
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(genreNamesNoDuplicate, coll);
        if (genreNamesNoDuplicate.remove("")) {
            genreNamesNoDuplicate.add("");
        }

        int num = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, num);

        List<String> actualGenreNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualGenreNames.add(categoryListItem.getTitle());
        }
        assertThat(actualGenreNames, is(equalTo(genreNamesNoDuplicate)));
    }

    @Test
    public void findCategoryListItem_Genre_002() throws Exception {
        List<String> expectedGenreNames = new ArrayList<>();
        Collections.addAll(expectedGenreNames, "Genre3");

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 3, 1);

        List<String> actualGenreNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualGenreNames.add(categoryListItem.getTitle());
        }
        assertThat(actualGenreNames, is(equalTo(expectedGenreNames)));
    }

    @Test
    public void findCategoryListItem_Playlist_001() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> mPairPlaylistContent : mPlaylistContent) {
            playlistNames.add(mPairPlaylistContent.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, mPlaylistContent.size());

        List<String> actualPlaylistNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualPlaylistNames.add(categoryListItem.getTitle());
        }
        assertThat(actualPlaylistNames, is(equalTo(playlistNames)));
    }

    @Test
    public void findCategoryListItem_Playlist_002() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> mPairPlaylistContent : mPlaylistContent) {
            playlistNames.add(mPairPlaylistContent.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);
        List<String> expectedplaylistNames = playlistNames.subList(9,29);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 10, 20);

        List<String> actualPlaylistNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualPlaylistNames.add(categoryListItem.getTitle());
        }
        assertThat(actualPlaylistNames, is(equalTo(expectedplaylistNames)));
    }

    @Test
    public void findCategoryListItem_Track_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            trackNames.add(metaDataContent.getTrackName());
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(trackNamesNoDuplicate, coll);
        if (trackNamesNoDuplicate.remove("")) {
            trackNamesNoDuplicate.add("File0-0-4");
        }
        int num = mContentManager.findCategoryListItemNum(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, num);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(trackNamesNoDuplicate)));
    }

    @Test
    public void findCategoryListItem_Track_002() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            trackNames.add(metaDataContent.getTrackName());
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);
        List<String> expectedTrackNames = trackNamesNoDuplicate.subList(2,12);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 3, 10);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_AlbumInArtist_001() throws Exception {
        List<String> expectedAlbumNames = new ArrayList<>();
        Collections.addAll(expectedAlbumNames, "Album2", "Album3", "");

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 7);

        int num = mContentManager.findCategoryListItemNum(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, num);

        List<String> actualAlbumNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : albums) {
            actualAlbumNames.add(categoryListItem.getTitle());
        }
        assertThat(actualAlbumNames, is(equalTo(expectedAlbumNames)));
    }

    @Test
    public void findCategoryList_AlbumInArtist_002() throws Exception {
        List<String> expectedAlbumNames = new ArrayList<>();
        Collections.addAll(expectedAlbumNames, "Album2");

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 1);

        List<String> actualAlbumNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : albums) {
            actualAlbumNames.add(categoryListItem.getTitle());
        }
        assertThat(actualAlbumNames, is(equalTo(expectedAlbumNames)));
    }

    @Test
    public void findCategoryList_TrackInAlbum_001() throws Exception {
        List<String> expectedTrackNames = new ArrayList<>();
        Collections.addAll(expectedTrackNames, "Track1-1-2", "Track1-1-1");

        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.SONG, 1, 2);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_TrackInAlbum_002() throws Exception {
        List<String> expectedTrackNames = new ArrayList<>();
        Collections.addAll(expectedTrackNames, "Track1-1-2");

        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.SONG, 1, 1);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_TrackInAlbumInArtist_001() throws Exception {
        List<String> expectedTrackNames = new ArrayList<>();
        Collections.addAll(expectedTrackNames, "Track1-1-2", "Track1-1-1");

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.SONG, 1, 2);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_TrackInAlbumInArtist_002() throws Exception {
        List<String> expectedTrackNames = new ArrayList<>();
        Collections.addAll(expectedTrackNames, "Track1-1-2");

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.SONG, 1, 1);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    public class TrackNumberComparator implements Comparator<MetaDataContent> {
        Collator mCollator;
        TrackNumberComparator(Collator collator) {
            mCollator = collator;
        }
        @Override
        public int compare(MetaDataContent metaDataContent, MetaDataContent t1) {

            return mCollator.compare(metaDataContent.getTrackNumber(), t1.getTrackNumber());
        }
    }
    @Test
    public void findCategoryList_TrackInArtist_001() throws Exception {
        List<String> trackNames = new ArrayList<String>(){
            {
                add("Track1-1-2");
                add("Track1-1-1");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
            }
        };

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.SONG, 1, 5);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(trackNames)));
    }

    @Test
    public void findCategoryList_TrackInArtist_002() throws Exception {
        List<String> expectedTrackNames = new ArrayList<>();
        Collections.addAll(expectedTrackNames, "Track1-1-2", "Track1-1-1");

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.SONG, 1, 2);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_TrackInGenre_001() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getGenreName().equals("Genre2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 5);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(trackNamesNoDuplicate)));
    }

    @Test
    public void findCategoryList_TrackInGenre_002() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getGenreName().equals("Genre2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);
        List<String> expectedTrackNames = trackNamesNoDuplicate.subList(0,2);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 2);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_TrackInPlaylist_001() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            playlistNames.add(pair.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);

        List<Long> playlistEntryIds = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            if (pair.first == playlistNames.get(1)) {
                playlistEntryIds = mPlaylistContent.get(1).second;
                    break;
                }
        }
        List<String> trackNames = new ArrayList<>();
        for (Long trackId : playlistEntryIds) {
            trackNames.add(metaDataContents.get(trackId.intValue() - 1).getTrackName());
        }

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 16);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(trackNames)));
    }

    @Test
    public void findCategoryList_TrackInPlaylist_002() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            playlistNames.add(pair.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);

        List<Long> playlistEntryIds = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            if (pair.first == playlistNames.get(1)) {
                playlistEntryIds = mPlaylistContent.get(1).second;
                    break;
                }
        }
        List<String> trackNames = new ArrayList<>();
        for (Long trackId : playlistEntryIds) {
            trackNames.add(metaDataContents.get(trackId.intValue() - 1).getTrackName());
        }
        List<String> expectedTrackNames = trackNames.subList(1,5);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 2, 4);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryList_TrackInPlaylist_003() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            playlistNames.add(pair.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);

        List<Long> playlistEntryIds = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            if (pair.first == playlistNames.get(1)) {
                playlistEntryIds = mPlaylistContent.get(1).second;
                    break;
                }
            }
        List<String> trackNames = new ArrayList<>();
        for (Long trackId : playlistEntryIds) {
            trackNames.add(metaDataContents.get(trackId.intValue() - 1).getTrackName());
        }
        List<String> expectedTrackNames = trackNames.subList(1,16);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 2, 100);

        List<String> actualTrackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : tracks) {
            actualTrackNames.add(categoryListItem.getTitle());
        }
        assertThat(actualTrackNames, is(equalTo(expectedTrackNames)));
    }

    @Test
    public void findCategoryListItem_Album_003() throws Exception {
        List<String> albumNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            albumNames.add(metaDataContent.getAlbumName());
        }
        List<String> albumNamesNoDuplicate = new ArrayList<>(new HashSet<String>(albumNames));
        Collections.sort(albumNamesNoDuplicate);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 0);

        assertThat(categoryListItems, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryListItem_Artist_003() throws Exception {
        List<String> artistNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            artistNames.add(metaDataContent.getArtistName());
        }
        List<String> artistNamesNoDuplicate = new ArrayList<>(new HashSet<String>(artistNames));
        Collections.sort(artistNamesNoDuplicate);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 0);

        assertThat(categoryListItems, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryListItem_Genre_003() throws Exception {
        List<String> genreNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            genreNames.add(metaDataContent.getGenreName());
        }
        List<String> genreNamesNoDuplicate = new ArrayList<>(new HashSet<String>(genreNames));
        Collections.sort(genreNamesNoDuplicate);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 0);

        assertThat(categoryListItems, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryListItem_Playlist_003() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> mPairPlaylistContent : mPlaylistContent) {
            playlistNames.add(mPairPlaylistContent.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 0);

        assertThat(categoryListItems, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryListItem_Track_003() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            trackNames.add(metaDataContent.getTrackName());
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 0);

        assertThat(categoryListItems, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryList_AlbumInArtist_003() throws Exception {
        List<String> albumNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getArtistName().equals("Artist2")) {
                albumNames.add(metaDataContent.getAlbumName());
            }
        }
        List<String> albumNamesNoDuplicate = new ArrayList<>(new HashSet<String>(albumNames));
        Collections.sort(albumNamesNoDuplicate);

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 0);

        assertThat(albums, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryList_TrackInAlbum_003() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getAlbumName().equals("Album2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.SONG, 1, 0);

        assertThat(tracks, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryList_TrackInAlbumInArtist_003() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getArtistName().equals("Artist2") && metaDataContent.getAlbumName().equals("Album2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.SONG, 1, 0);

        assertThat(tracks, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryList_TrackInArtist_003() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getArtistName().equals("Artist2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.SONG, 1, 0);

        assertThat(tracks, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test
    public void findCategoryList_TrackInGenre_003() throws Exception {
        List<String> trackNames = new ArrayList<>();
        for (MetaDataContent metaDataContent : metaDataContents) {
            if (metaDataContent.getGenreName().equals("Genre2")) {
                trackNames.add(metaDataContent.getTrackName());
            }
        }
        List<String> trackNamesNoDuplicate = new ArrayList<>(new HashSet<String>(trackNames));
        Collections.sort(trackNamesNoDuplicate);

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 0);

        assertThat(tracks, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // 要メンテ @Test
    public void findCategoryList_TrackInPlaylist_004() throws Exception {
        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            playlistNames.add(pair.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);

        List<Long> playlistEntryIds = new ArrayList<>();
        for (Pair<String, List<Long>> pair : mPlaylistContent) {
            if (pair.first == playlistNames.get(1)) {
                playlistEntryIds = mPlaylistContent.get(1).second;
                break;
            }
        }
        List<String> trackNames = new ArrayList<>();
        for (Long trackId : playlistEntryIds) {
            trackNames.add(metaDataContents.get(trackId.intValue() - 1).getTrackName());
        }

        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.SONG, 1, 0);

        assertThat(tracks, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    @Test(expected=NullPointerException.class)
    public void findCategoryListItem_Error_001() throws Exception {
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(null, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
    }

    @Test(expected=NullPointerException.class)
    public void findCategoryListItem_Error_002() throws Exception {
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, null, CategoryKind.ALBUM, 1, 6);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_003() throws Exception {
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 0, 6);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_004() throws Exception {
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, -1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_005() throws Exception {
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.UNKNOWN, 1, 6);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_006() throws Exception {
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.COMPOSER, 1, 6);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_011() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ARTIST, 1, 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_012() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.GENRE, 1, 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_013() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.PLAYLIST, 1, 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_014() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.COMPOSER, 1, 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_015() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.UNKNOWN, 1, 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_021() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.ALBUM, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_022() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.ARTIST, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_023() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.GENRE, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_024() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.PLAYLIST, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_025() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.COMPOSER, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_026() throws Exception {
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.UNKNOWN, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_031() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.ALBUM, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_032() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.ARTIST, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_033() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.GENRE, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_034() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.PLAYLIST, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_035() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.COMPOSER, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_036() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.UNKNOWN, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_041() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.ALBUM, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_042() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.ARTIST, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_043() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.GENRE, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_044() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.PLAYLIST, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_045() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.UNKNOWN, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_046() throws Exception {
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.COMPOSER, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_051() throws Exception {
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        List<CategoryListItem> tests = mContentManager.findCategoryListItems(mStorageVolumeId, tracks.get(1).getId(), CategoryKind.UNKNOWN, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_052() throws Exception {
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        List<CategoryListItem> tests = mContentManager.findCategoryListItems(mStorageVolumeId, tracks.get(1).getId(), CategoryKind.COMPOSER, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_053() throws Exception {
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        List<CategoryListItem> tests = mContentManager.findCategoryListItems(mStorageVolumeId, tracks.get(1).getId(), CategoryKind.ALBUM, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_054() throws Exception {
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        List<CategoryListItem> tests = mContentManager.findCategoryListItems(mStorageVolumeId, tracks.get(1).getId(), CategoryKind.ARTIST, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_055() throws Exception {
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        List<CategoryListItem> tests = mContentManager.findCategoryListItems(mStorageVolumeId, tracks.get(1).getId(), CategoryKind.GENRE, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_056() throws Exception {
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        List<CategoryListItem> tests = mContentManager.findCategoryListItems(mStorageVolumeId, tracks.get(1).getId(), CategoryKind.PLAYLIST, 1, 5);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_061() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.ARTIST, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_062() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.ALBUM, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_063() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.GENRE, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_064() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.PLAYLIST, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_065() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.UNKNOWN, 1, 2);
    }

    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListItem_Error_066() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.COMPOSER, 1, 2);
    }

    @Test
    public void findFilePath_Track_001() throws Exception {
        String expectedFilePath = mMountPath + "/File0-0-4.mp3";

        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 16);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, tracks.get(0).getId());

        assertThat(filePath, is(equalTo(expectedFilePath)));
    }


    @Test
    public void findFilePath_TrackInAlbum_001() throws Exception {
        String expectedFilePath = mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3";

        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(1).getId(), CategoryKind.SONG, 1, 2);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, tracks.get(0).getId());

        assertThat(filePath, is(equalTo(expectedFilePath)));
    }

    @Test
    public void findFilePath_TrackInAlbumInArtist_001() throws Exception {
        String expectedFilePath = mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3";

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, albums.get(0).getId(), CategoryKind.SONG, 1, 2);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, tracks.get(0).getId());

        assertThat(filePath, is(equalTo(expectedFilePath)));
    }

    @Test
    public void findFilePath_TrackInArtist_001() throws Exception {
        String expectedFilePath = mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3";

        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 6);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.SONG, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, tracks.get(0).getId());

        assertThat(filePath, is(equalTo(expectedFilePath)));
    }

    @Test
    public void findFilePath_TrackInGenre_001() throws Exception {
        String expectedFilePath = mMountPath + rootFolderEntities.get(1).getPathWithoutMountPath();

        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, tracks.get(0).getId());

        assertThat(filePath, is(equalTo(expectedFilePath)));
    }

    @Test
    public void findFilePath_TrackInPlaylist_001() throws Exception {
        String expectedFilePath = mMountPath + rootFolderEntities.get(1).getPathWithoutMountPath();

        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, playlists.get(1).getId(), CategoryKind.SONG, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, tracks.get(1).getId());

        assertThat(filePath, is(equalTo(expectedFilePath)));
    }

    @Test(expected = NullPointerException.class)
    public void findFilePath_Error_001() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 5);
        String filePath = mContentManager.findFilePath(null, tracks.get(0).getId());
    }

    @Test(expected = NullPointerException.class)
    public void findFilePath_Error_002() throws Exception {
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, (CategoryListItem.Id) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_011() throws Exception {

        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, albums.get(0).getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_012() throws Exception {

        List<CategoryListItem> list = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, list.get(0).getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_013() throws Exception {

        List<CategoryListItem> list = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, 5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, list.get(0).getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_014() throws Exception {
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, 4);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(mStorageVolumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, 2);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, albums.get(0).getId());
    }
}