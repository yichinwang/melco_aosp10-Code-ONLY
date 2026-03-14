/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.icu.text.Collator;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.DiffScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileContent;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MetaDataContent;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static java.lang.Thread.sleep;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@RunWith(AndroidJUnit4.class)
public class PlaylistScanTest {
    private ContentManagerImpl mContentManager;
    private StorageDeviceReceiverImpl mReceiver;
    private Locale mLocale = new Locale("en", "US");
    private Context mContext = InstrumentationRegistry.getTargetContext();
    private String mVolumeId = "VOLUME1";
    private String mMountPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath(), "Playlist").toString();
    private StorageVolumeInfo.Id mStorageVolumeId = ContentManagerTestUtil.newStorageVolumeInfoId(mVolumeId);
    private static final String ROOT_DIR = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/Playlist";

    private ContentManager.MountListener mMountListener;
    private ContentManager.ContentListener mContentListener;
    private ContentManager.ScanListener mScanListener;


    private List<FolderFileContent> allFolderFileEntities = new ArrayList<FolderFileContent>() {
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-1.mp3", 1234567, 10000, "/File0-0-1.mp3", "")); // 2
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-2.mp3", 1234567, 10000, "/File0-0-2.mp3", "")); // 3
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-3.mp3", 1234567, 10000, "/File0-0-3.mp3", "")); // 4
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1", 1234567, 0, "/Folder1", "")); // 5
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2", 1234567, 0, "/Folder2", "")); // 6
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder3", 1234567, 0, "/Folder3", "")); // 7
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-1", 1234567, 0, "/Folder1/Folder1-1", "")); // 8
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-2", 1234567, 0, "/Folder1/Folder1-2", "")); // 9
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-1.mp3", 1234567, 10000, "/Folder1/Folder1-1/File1-1-1.mp3", "")); // 10
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-2.mp3", 1234567, 10000, "/Folder1/Folder1-1/File1-1-2.mp3", "")); // 11
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-1.mp3", 1234567, 10000, "/Folder1/Folder1-2/File1-2-1.mp3", "")); // 12
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-2.mp3", 1234567, 10000, "/Folder1/Folder1-2/File1-2-2.mp3", "")); // 13
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-3.mp3", 1234567, 10000, "/Folder1/Folder1-2/File1-2-3.mp3", "")); // 14
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-1.mp3", 1234567, 10000, "/Folder2/File2-0-1.mp3", "")); // 15
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-2.mp3", 1234567, 10000, "/Folder2/File2-0-2.mp3", "")); // 16
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2-1", 1234567, 0, "/Folder2/Folder2-1", "")); // 17
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-1.mp3", 1234567, 10000, "/Folder2/Folder2-1/File2-1-1.mp3", "")); // 18
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-2.mp3", 1234567, 10000, "/Folder2/Folder2-1/File2-1-2.mp3", "")); // 19
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-3.mp3", 1234567, 10000, "/Folder2/Folder2-1/File2-1-3.mp3", "")); // 20
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-1.mp3", 1234567, 10000, "/Folder3/File3-0-1.mp3", "")); // 21
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-2.mp3", 1234567, 10000, "/Folder3/File3-0-2.mp3", "")); // 22
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-3.mp3", 1234567, 10000, "/Folder3/File3-0-3.mp3", "")); // 23
        }
    };

    private List<MetaDataContent> metaDataContents = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("Track0-0-1").trackNumber(1).albumName("Album1").artistName("Artist1").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Track0-0-2").trackNumber(2).albumName("Album1").artistName("Artist1").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Track0-0-3").trackNumber(3).albumName("Album1").artistName("Artist1").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(10)).trackName("Track1-1-1").trackNumber(1).albumName("Album2").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("Track1-1-2").trackNumber(2).albumName("Album2").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("Track1-2-1").trackNumber(1).albumName("Album3").artistName("Artist2").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("Track1-2-2").trackNumber(2).albumName("Album3").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName("Track1-2-3").trackNumber(3).albumName("Album3").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Track2-0-1").trackNumber(1).albumName("Album4").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("Track2-0-2").trackNumber(2).albumName("Album4").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(18)).trackName("Track2-1-1").trackNumber(1).albumName("Album5").artistName("Artist3").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName("Track2-1-2").trackNumber(2).albumName("Album5").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(20)).trackName("Track2-1-3").trackNumber(3).albumName("Album5").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(21)).trackName("Track3-0-1").trackNumber(1).albumName("Album6").artistName("Artist4").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(22)).trackName("Track3-0-2").trackNumber(2).albumName("Album6").artistName("Artist4").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(23)).trackName("Track3-0-3").trackNumber(3).albumName("Album6").artistName("Artist4").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
        }
    };

    private List<Pair<String, List<String>>> mPlaylistContent = new ArrayList<Pair<String, List<String>>>() {
        {
            add(new Pair<String, List<String>>("playlist_m3u8_max_content", Collections.nCopies(1000, mMountPath + "/Folder3/File3-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u8_order_change", Arrays.asList(
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u8_over_content", Collections.nCopies(1000, mMountPath + "/Folder3/File3-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u8_utf8", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u8_utf8_no_bom", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_max_content", Collections.nCopies(1000, mMountPath + "/Folder3/File3-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_order_change", Arrays.asList(
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_over_content", Collections.nCopies(1000, mMountPath + "/Folder3/File3-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_utf16be", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_utf16le", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_utf8", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_m3u_utf8_no_bom", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_max_content", Collections.nCopies(1000, mMountPath + "/File0-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_order_change", Arrays.asList(
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_over_content", Collections.nCopies(1000, mMountPath + "/File0-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_utf16be", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_utf16le", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_utf8", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_pls_utf8_no_bom", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_rmp_max_content", Collections.nCopies(1000, mMountPath + "/File0-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_rmp_order_change", Arrays.asList(
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_rmp_over_content", Collections.nCopies(1000, mMountPath + "/File0-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_rmp_utf8", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_rmp_utf8_no_bom", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_wpl_max_content", Collections.nCopies(1000, mMountPath + "/File0-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_wpl_order_change", Arrays.asList(
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_wpl_over_content", Collections.nCopies(1000, mMountPath + "/File0-0-1.mp3")));
            add(new Pair<String, List<String>>("playlist_wpl_utf8", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
            add(new Pair<String, List<String>>("playlist_wpl_utf8_no_bom", Arrays.asList(
                    mMountPath + "/File0-0-1.mp3",
                    mMountPath + "/File0-0-2.mp3",
                    mMountPath + "/File0-0-3.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-1.mp3",
                    mMountPath + "/Folder1/Folder1-1/File1-1-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-1.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-2.mp3",
                    mMountPath + "/Folder1/Folder1-2/File1-2-3.mp3",
                    mMountPath + "/Folder2/File2-0-1.mp3",
                    mMountPath + "/Folder2/File2-0-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-1.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-2.mp3",
                    mMountPath + "/Folder2/Folder2-1/File2-1-3.mp3",
                    mMountPath + "/Folder3/File3-0-1.mp3",
                    mMountPath + "/Folder3/File3-0-2.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3",
                    mMountPath + "/Folder3/File3-0-3.mp3")));
        }
    };

    // 要メンテ @Before
    public void setUp() throws Exception {
        mReceiver = (StorageDeviceReceiverImpl) MddbModule.getStorageReceiver();
        mContentManager = (ContentManagerImpl) MddbModule.getContentManager();

        // テストファイルをコピー
        TestFileManager.loadTestFile("PlaylistScan", ROOT_DIR);

        // PC試験環境でUSBデバイス名取得できるようにする("usb1"固定)
        StorageDeviceReceiverImpl.StorageManagerWrapper storageManager =
                spy(new StorageDeviceReceiverImpl.StorageManagerWrapper());
        doReturn("usb1").when(storageManager).findVolumeDescriptionByUuid((Context) any(), anyString());
        mReceiver.setStorageManagerWrapper(storageManager);

        // USBマウントパスを試験用に書き換える
        StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPath);

        // インメモリDBに変更する
        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());
    }

    private void mountUsb(String mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath, uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
    }

    private static StorageVolumeInfo newStorageVolumeInfo(String uuid, @MediaKind int mediaKind, @NonNull String volumeName, @NonNull String mountPath) {
        return ContentManagerTestUtil.newStorageVolumeInfo(uuid, mediaKind, volumeName, mountPath);
    }

    private static ContentInfo newContentInfo(@ContentKind int contentKind, boolean isExistScannedContent, boolean isExistUnScannedContent) {
        return ContentManagerTestUtil.newContentInfo(contentKind, isExistScannedContent, isExistUnScannedContent);
    }

    private static ScanInfo newScanInfo(@ScanStatus int scanStatus, boolean isMddbSizeLimitReached, boolean isContentNumLimitReached, boolean isMddbError) {
        return ContentManagerTestUtil.newScanInfo(scanStatus, isMddbSizeLimitReached, isContentNumLimitReached, isMddbError);
    }

    // 要メンテ @After
    public void tearDown() throws Exception {
        MddbModule.stop();
    }

    private List<String> getTrackNamesFromFilePaths(List<String> filePaths) {
        List<Long> folderFileIds = new ArrayList<>();
        for (String filePath : filePaths) {
            String filePathWithoutMountPath = filePath.replace(mMountPath, "");
            Long folderFileId = 2L;
            for (FolderFileContent folderFileContent : allFolderFileEntities) {
                if (filePathWithoutMountPath.equals(folderFileContent.getPathWithoutMountPath())) {
                    folderFileIds.add(folderFileId);
                    break;
                }
                folderFileId++;
            }
        }
        List<String> trackNames = new ArrayList<>();
        for (Long fileId : folderFileIds) {
            for (MetaDataContent metaDataContent : metaDataContents) {
                if (metaDataContent.getFolderFileListItemId().getId() == fileId) {
                    trackNames.add(metaDataContent.getTrackName());
                    break;
                }
            }
        }
        return trackNames;
    }

    private List<String> getTrackNames(List<CategoryListItem> categoryListItems) {
        List<String> trackNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            trackNames.add(categoryListItem.getTitle());
        }
        return trackNames;
    }

    private List<String> getFilePathsByPlaylistName(String playlistName) {
        for (Pair<String, List<String>> pair : mPlaylistContent) {
            if (pair.first.equals(playlistName)) {
                return pair.second;
            }
        }
        return null;
    }

    @Test
    public void dummy() {

    }

    // @Test
    public void playlistScan_001() throws Exception {
        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {

            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {

            }
        });
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        mContentManager.subscribeContentListener(new ContentManager.ContentListener() {
            @Override
            public void onContentUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ContentInfo contentInfo) {
                switch (contentInfo.getContentKind()) {
                    case ContentKind.METADATA: {
                        if (false == contentInfo.isExistUnScannedContent()) {
                            countDownLatch.countDown();
                        }
                        break;
                    }
                    default: {
                        break;
                    }
                }
            }
        });
        mContentManager.subscribeScanListener(new ContentManager.ScanListener() {
            @Override
            public void onScanInfoUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ScanInfo scanInfo) {

            }
        });

        // マウント
        mountUsb(mMountPath, "uuid1");

        countDownLatch.await();

        StorageVolumeInfo.Id storageVolumeInfoId = ContentManagerTestUtil.newStorageVolumeInfoId("uuid1");
        int playlistNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(mPlaylistContent.size()));

        List<String> playlistNames = new ArrayList<>();
        for (Pair<String, List<String>> mPairPlaylistContent : mPlaylistContent) {
            playlistNames.add(mPairPlaylistContent.first);
        }
        Collator coll = Collator.getInstance(mLocale);
        coll.setStrength(Collator.PRIMARY);
        Collections.sort(playlistNames, coll);
        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(storageVolumeInfoId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);

        List<String> actualPlaylistNames = new ArrayList<>();
        for (CategoryListItem categoryListItem : categoryListItems) {
            actualPlaylistNames.add(categoryListItem.getTitle());
        }
        assertThat(playlistNames, is(equalTo(actualPlaylistNames)));

        int playlistTrackNum = 0;
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(0).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(0)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(1).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(1)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(2).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(2)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(3).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(3)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(4).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(4)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(5).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(5)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(6).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(6)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(7).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(7)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(8).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(8)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(9).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(9)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(10).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(10)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(11).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(11)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(12).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(12)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(13).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(13)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(14).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(14)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(15).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(15)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(16).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(16)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(17).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(17)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(18).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(18)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(19).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(19)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(20).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(20)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(21).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(21)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(22).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(22)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(23).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(23)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(24).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(24)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(25).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(25)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(26).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(26)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(27).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(27)).size()));
        playlistTrackNum = mContentManager.findCategoryListItemNum(storageVolumeInfoId, categoryListItems.get(28).getId(), CategoryKind.SONG);
        assertThat(playlistTrackNum, is(getFilePathsByPlaylistName(playlistNames.get(28)).size()));

        List<CategoryListItem> playlistTracks = null;
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(0).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(0))))));
        for (int i = 0; i < playlistTracks.size(); i++) {
            for (int j = i + 1; j < playlistTracks.size(); j++) {
                assertThat(playlistTracks.get(i).getId(), is(not(equalTo(playlistTracks.get(j).getId()))));
            }
        }
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(1).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(1))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(2).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(2))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(3).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(3))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(4).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(4))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(5).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(5))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(6).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(6))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(7).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(7))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(8).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(8))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(9).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(9))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(10).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(10))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(11).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(11))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(12).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(12))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(13).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(13))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(14).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(14))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(15).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(15))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(16).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(16))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(17).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(17))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(18).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(18))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(19).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(19))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(20).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(20))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(21).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(21))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(22).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(22))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(23).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(23))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(24).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(24))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(25).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(25))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(26).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(26))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(27).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(27))))));
        playlistTracks = mContentManager.findCategoryListItems(storageVolumeInfoId, categoryListItems.get(28).getId(), CategoryKind.SONG, 1, 10000);
        assertThat(getTrackNames(playlistTracks), is(equalTo(getTrackNamesFromFilePaths(getFilePathsByPlaylistName(playlistNames.get(28))))));

    }
}