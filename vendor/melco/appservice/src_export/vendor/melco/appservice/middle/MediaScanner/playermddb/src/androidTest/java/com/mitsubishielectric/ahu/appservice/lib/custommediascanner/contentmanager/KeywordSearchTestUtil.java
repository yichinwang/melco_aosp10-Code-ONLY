/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.MetaDataScanner.*;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import android.util.Pair;

import com.mitsubishielectric.ahu.lib.TestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.TestFileManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// KeywordSearchリスト試験用Utility
public class KeywordSearchTestUtil {
    private final Bitmap mChangeBitmap;

    KeywordSearchTestUtil() {
        String COVERART_PATH = InstrumentationRegistry.getTargetContext().getFilesDir().getPath();
        deleteFolderFile(COVERART_PATH);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", COVERART_PATH);

        // ファイルパス設定
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        String filePath = COVERART_PATH + "/01_Track.mp3";
        retriever.setDataSource(filePath);

        // Bitmapファイル生成
        byte[] picture = retriever.getEmbeddedPicture();
        Bitmap picBitmap = BitmapFactory.decodeByteArray(picture, 0, picture.length);
        mChangeBitmap = Bitmap.createScaledBitmap(picBitmap, 50, 50, true);
    }

    // FolderFile
    private final List<FolderFileContent> allFolderFileEntities = new ArrayList<FolderFileContent>() {
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-1.mp3", 1234567, 100, "/File0-0-1.mp3", "")); // 2
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-2.mp3", 1234567, 100, "/File0-0-2.mp3", "")); // 3
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-3.mp3", 1234567, 100, "/File0-0-3.mp3", "")); // 4
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-4.mp3", 1234567, 100, "/File0-0-4.mp3", "")); // 5
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1", 1234567, 0, "/Folder1", "")); // 6
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2", 1234567, 0, "/Folder2", "")); // 7
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder3", 1234567, 0, "/Folder3", "")); // 8
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-1", 1234567, 0, "/Folder1/Folder1-1", "")); // 9
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-2", 1234567, 0, "/Folder1/Folder1-2", "")); // 10
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-1.mp3", 1234567, 100, "/Folder1/Folder1-1/File1-1-1.mp3", "")); // 11
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-2.mp3", 1234567, 100, "/Folder1/Folder1-1/File1-1-2.mp3", "")); // 12
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-1.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-1.mp3", "")); // 13
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-2.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-2.mp3", "")); // 14
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-3.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-3.mp3", "")); // 15
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-1.mp3", 1234567, 100, "/Folder2/File2-0-1.mp3", "")); // 16
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-2.mp3", 1234567, 100, "/Folder2/File2-0-2.mp3", "")); // 17
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2-1", 1234567, 0, "/Folder2/Folder2-1", "")); // 18
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-1.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-1.mp3", "")); // 19
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-2.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-2.mp3", "")); // 20
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-3.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-3.mp3", "")); // 21
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-1.mp3", 1234567, 100, "/Folder3/File3-0-1.mp3", "")); // 22
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-2.mp3", 1234567, 100, "/Folder3/File3-0-2.mp3", "")); // 23
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-3.mp3", 1234567, 100, "/Folder3/File3-0-3.mp3", "")); // 24
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-4.mp3", 1234567, 100, "/Folder3/File3-0-4.mp3", "")); // 25
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-5.mp3", 1234567, 100, "/Folder3/File3-0-5.mp3", "")); // 26
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-6.mp3", 1234567, 100, "/Folder3/File3-0-6.mp3", "")); // 27
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-7.mp3", 1234567, 100, "/Folder3/File3-0-7.mp3", "")); // 28
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-8.mp3", 1234567, 100, "/Folder3/File3-0-8.mp3", "")); // 29
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-9.mp3", 1234567, 100, "/Folder3/File3-0-9.mp3", "")); // 30
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder3-1", 1234567, 0, "/Folder3/Folder3-1", "")); // 31
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-1.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-1.mp3", "")); // 32
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-2.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-2.mp3", "")); // 33
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-3.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-3.mp3", "")); // 34
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-4.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-4.mp3", "")); // 35
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-5.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-5.mp3", "")); // 36
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-6.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-6.mp3", "")); // 37
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-7.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-7.mp3", "")); // 38
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-8.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-8.mp3", "")); // 39
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-9.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-9.mp3", "")); // 40
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-10.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-10.mp3", "")); // 41
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-11.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-11.mp3", "")); // 42
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-12.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-12.mp3", "")); // 43
            add(new FolderFileContent(FolderFileKind.FILE, "File3-1-13.mp3", 1234567, 100, "/Folder3/Folder3-1/File3-1-13.mp3", "")); // 44
        }
    };

    // ROOT
    private final List<FolderFileContent> rootFolderEntities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(0)); // 2
            add(allFolderFileEntities.get(1)); // 3
            add(allFolderFileEntities.get(2)); // 4
            add(allFolderFileEntities.get(3)); // 5
            add(allFolderFileEntities.get(4)); // 6
            add(allFolderFileEntities.get(5)); // 7
            add(allFolderFileEntities.get(6)); // 8
        }
    };

    // Folder1
    private final List<FolderFileContent> folder1Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(7)); // 9
            add(allFolderFileEntities.get(8)); // 10
        }
    };

    // Folder1-1
    private final List<FolderFileContent> folder11Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(9)); // 11
            add(allFolderFileEntities.get(10)); // 12
        }
    };

    // Folder1-2
    private final List<FolderFileContent> folder12Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(11)); // 13
            add(allFolderFileEntities.get(12)); // 14
            add(allFolderFileEntities.get(13)); // 15
        }
    };

    // Folder2
    private final List<FolderFileContent> folder2Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(14)); // 16
            add(allFolderFileEntities.get(15)); // 17
            add(allFolderFileEntities.get(16)); // 18
        }
    };

    // Folder2-1
    private final List<FolderFileContent> folder21Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(17)); // 19
            add(allFolderFileEntities.get(18)); // 20
            add(allFolderFileEntities.get(19)); // 21
        }
    };

    // Folder3
    private final List<FolderFileContent> folder3Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(20)); // 22
            add(allFolderFileEntities.get(21)); // 23
            add(allFolderFileEntities.get(22)); // 24
            add(allFolderFileEntities.get(23)); // 25
            add(allFolderFileEntities.get(24)); // 26
            add(allFolderFileEntities.get(25)); // 27
            add(allFolderFileEntities.get(26)); // 28
            add(allFolderFileEntities.get(27)); // 29
            add(allFolderFileEntities.get(28)); // 30
            add(allFolderFileEntities.get(29)); // 31
        }
    };

    // Folder3-1
    private final List<FolderFileContent> folder31Entities = new ArrayList<FolderFileContent>(){
        {
            add(allFolderFileEntities.get(30)); // 32
            add(allFolderFileEntities.get(31)); // 33
            add(allFolderFileEntities.get(32)); // 34
            add(allFolderFileEntities.get(33)); // 35
            add(allFolderFileEntities.get(34)); // 36
            add(allFolderFileEntities.get(35)); // 37
            add(allFolderFileEntities.get(36)); // 38
            add(allFolderFileEntities.get(37)); // 39
            add(allFolderFileEntities.get(38)); // 40
            add(allFolderFileEntities.get(39)); // 41
            add(allFolderFileEntities.get(40)); // 42
            add(allFolderFileEntities.get(41)); // 43
            add(allFolderFileEntities.get(42)); // 44
        }
    };

    // MetaData
    @SuppressWarnings("SpellCheckingInspection")
    private final List<MetaDataContent> metaDataContents = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("LARGEsmall").trackNumber(1).albumName("Album1").artistName("Artist1").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("SPACE1 SPACE1 SPACE1").trackNumber(2).albumName("Album1").artistName("Artist1").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("SPACE2　SPACE2　SPACE2").trackNumber(3).albumName("Album1").artistName("Artist1").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(5)).trackName("SPACE3 SPACE3　SPACE3").trackNumber(0).albumName("").artistName("").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("SPACE4 　SPACE4").trackNumber(0).albumName("Album2").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("AND and ＡＮＤ").trackNumber(2).albumName("Album2").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("OR or ＯＲ").trackNumber(1).albumName("Album3").artistName("Artist2").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName(
                    "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")
                    .trackNumber(2).albumName("Album3").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("ABC DEF GHI").trackNumber(3).albumName("").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("Duplication Duplication").trackNumber(1).albumName("Album4").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(17)).trackName("^$¥A¥Z¥z¥B¥b").trackNumber(2).albumName("Album4").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName(".*+?{n}{n,}{n,m}").trackNumber(1).albumName("Album5").artistName("Artist3").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(20)).trackName("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]").trackNumber(2).albumName("Album5").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(21)).trackName("\\d¥D¥w¥W¥s¥S").trackNumber(3).albumName("Album5").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(22)).trackName("あいうえお").trackNumber(1).albumName("Album6").artistName("Artist4").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(23)).trackName("アイウエオ").trackNumber(2).albumName("Album6").artistName("Artist4").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(24)).trackName("ｱｲｳｴｵ").trackNumber(3).albumName("Album6").artistName("Artist4").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(25)).trackName("漢字").trackNumber(4).albumName("Album6").artistName("Artist4").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(26)).trackName("JKL MNO JKL").trackNumber(5).albumName("Album6").artistName("Artist4").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(27)).trackName("JKL MNO").trackNumber(6).albumName("Album6").artistName("Artist4").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(28)).trackName("JKL2").trackNumber(7).albumName("Album6").artistName("Artist4").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(29)).trackName("JKL1").trackNumber(8).albumName("Album6").artistName("Artist4").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(30)).trackName("JKL").trackNumber(9).albumName("Album6").artistName("Artist4").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(32)).trackName("mnñop").trackNumber(1).albumName("Album7").artistName("Artist5").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(33)).trackName("MNÑOP").trackNumber(2).albumName("Album7").artistName("Artist5").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(34)).trackName("еёжзий").trackNumber(3).albumName("Album7").artistName("Artist5").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(35)).trackName("ЕЁЖЗИЙ").trackNumber(4).albumName("Album7").artistName("Artist5").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(36)).trackName("äöüaou").trackNumber(5).albumName("Album7").artistName("Artist5").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(37)).trackName("ÄÖÜAOU").trackNumber(6).albumName("Album7").artistName("Artist5").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(38)).trackName("ガギグゲゴ").trackNumber(7).albumName("Album7").artistName("Artist5").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(39)).trackName("カキクケコ").trackNumber(8).albumName("Album7").artistName("Artist5").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(40)).trackName("パピプペポ").trackNumber(9).albumName("Album7").artistName("Artist5").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(41)).trackName("ｶﾞｷﾞｸﾞｹﾞｺﾞ").trackNumber(10).albumName("Album7").artistName("Artist5").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(42)).trackName("ÆæØøßẞŁł").trackNumber(11).albumName("Album7").artistName("Artist5").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(43)).trackName("AaOossSSLl").trackNumber(12).albumName("Album7").artistName("Artist5").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(44)).trackName("ÐÞðþ").trackNumber(13).albumName("Album7").artistName("Artist5").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());

            // 最大値試験用
            final int MAXLISTTEST_NUM = 200;
            final int MAXLISTTEST_OFFSET = 40;
            for (int i = 0; i < MAXLISTTEST_NUM; i++) {
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(i + MAXLISTTEST_OFFSET)).trackName("MaxListNum" + String.format("%03d", i)) .trackNumber(4).albumName("Album7").artistName("Artist5").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            }
        }
    };

    // MetaData(アーティスト試験用)
    private final List<MetaDataContent> metaDataContents_ArtistTest = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_01").trackNumber(1).albumName("test_album_01").artistName("The AAA").genreName("R&B").albumArtistName("The AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_02").trackNumber(2).albumName("test_album_01").artistName("The  AAA").genreName("R&B").albumArtistName("The  AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_03").trackNumber(3).albumName("test_album_01").artistName("THE AAA").genreName("R&B").albumArtistName("THE AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_04").trackNumber(4).albumName("test_album_01").artistName("the AAA").genreName("R&B").albumArtistName("the AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_05").trackNumber(5).albumName("test_album_01").artistName("Ｔｈｅ AAA").genreName("R&B").albumArtistName("Ｔｈｅ AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_06").trackNumber(6).albumName("test_album_01").artistName("The　AAA").genreName("R&B").albumArtistName("The　AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_07").trackNumber(7).albumName("test_album_01").artistName("The ").genreName("R&B").albumArtistName("The ").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_08").trackNumber(8).albumName("test_album_01").artistName("The").genreName("R&B").albumArtistName("The").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_09").trackNumber(9).albumName("test_album_01").artistName(" The AAA").genreName("R&B").albumArtistName(" The AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_10").trackNumber(10).albumName("test_album_01").artistName("isThe AAA").genreName("R&B").albumArtistName("isThe AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_11").trackNumber(11).albumName("test_album_01").artistName("Thear").genreName("R&B").albumArtistName("Thear").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_12").trackNumber(12).albumName("test_album_01").artistName("AAA The").genreName("R&B").albumArtistName("AAA The").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_13").trackNumber(13).albumName("test_album_01").artistName("The:AAA").genreName("R&B").albumArtistName("The:AAA").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_14").trackNumber(14).albumName("test_album_01").artistName("The The The ").genreName("R&B").albumArtistName("The The The ").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(1)).trackName("Track_15").trackNumber(15).albumName("test_album_01").artistName("AAA").genreName("R&B").albumArtistName("AAA").diffScanStatus(DiffScanStatus.NEW).build());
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
            add(new Pair<>("playlist_m3u8_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<>("playlist_m3u8_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_charset_utf16be", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_charset_utf16le", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<>("playlist_m3u_include_invalid_header", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<>("playlist_m3u_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_charset_utf16be", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_charset_utf16le", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<>("playlist_pls_include_invalid_header", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_pls_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<>("playlist_rmp_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<>("playlist_rmp_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_rmp_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<>("playlist_rmp_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<>("playlist_wpl_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_include_synboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_wpl_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<>("playlist_wpl_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
        }
    };

    List<FolderFileContent>  updateParenPathOfFolderFileContents(List<FolderFileContent> folderFileContents, String parentPath) {
        List<FolderFileContent> ret = new ArrayList<>();
        for (FolderFileContent c : folderFileContents) {
            ret.add(new FolderFileContent(c.getFolderFileKind(), c.getFolderFileName(), c.getModDate(), c.getFileSize(), c.getPathWithoutMountPath(), parentPath));
        }
        return ret;
    }

    // スキャン実行
    public void executeScan(ContentManagerImpl contentManager, final String volumeId, final String volumeName, final String mountPath) {
        // Volume追加
        contentManager.addVolume(volumeId, volumeName, MediaKind.USB, mountPath, "", "");

        // FolderFileScan開始
        contentManager.updateScanStatus(volumeId, ScanStatus.FOLDEFFILE);
        // FolderFile生成
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(rootFolderEntities, mountPath), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder1Entities, mountPath + "/Folder1"), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder11Entities, mountPath + "/Folder1/Folder1-1"), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder12Entities, mountPath + "/Folder1/Folder1-2"), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder2Entities, mountPath + "/Folder2"), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder21Entities, mountPath + "/Folder2/Folder2-1"), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder3Entities, mountPath + "/Folder3"), false);
        contentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(folder31Entities, mountPath + "/Folder3/Folder3-1"), false);

        // MetaDataScan開始
        contentManager.updateScanStatus(volumeId, ScanStatus.METADATA);
        // MetaData生成
        for(List<MetaDataContent> contents : TestUtil.partition(metaDataContents, NUMBER_OF_REGISTER_PER_DB)){
            contentManager.addMetaDataContents(volumeId, contents);
        }
        contentManager.addMetaDataContents(volumeId, metaDataContents_ArtistTest);
        // Playlist生成
        int fileId = 0;
        for (Pair<String, List<Long>> pair :  mPlaylistContent) {
            contentManager.addPlaylistContent(volumeId, pair.first, pair.second, fileId++, DiffScanStatus.NEW);
        }

        // CoverArtScan開始
        contentManager.updateScanStatus(volumeId, ScanStatus.COVERART);
        // AlbumCoverArtを更新
        contentManager.updateAlbumCoverArt(volumeId, 1, 1, mChangeBitmap);
        contentManager.updateAlbumCoverArt(volumeId, 2, 2, mChangeBitmap);
        contentManager.updateAlbumCoverArt(volumeId, 3, 3, mChangeBitmap);
        contentManager.updateAlbumCoverArt(volumeId, 4, 4, mChangeBitmap);
        contentManager.updateAlbumCoverArt(volumeId, 5, 5, mChangeBitmap);
        contentManager.updateAlbumCoverArt(volumeId, 6, 6, mChangeBitmap);
        contentManager.updateAlbumCoverArt(volumeId, 7, 7, mChangeBitmap);

        // Scan完了
        contentManager.updateScanStatus(volumeId, ScanStatus.COMPLETE);
    }

    // フォルダの中身を削除
    static private void deleteFolderFile(String path) {
        File root = new File(path);
        File[] list = root.listFiles();
        if (list != null) {
            for (File item : list) {
                deleteFolderFile(item.getPath());
            }
        }
        //noinspection ResultOfMethodCallIgnored
        root.delete();
    }

    // List<CategoryListItem>からタイトルリスト生成
    @NonNull
    public List<String> createCategoryTitles(@NonNull List<CategoryListItem> items) {
        List<String> actualNames = new ArrayList<>();
        for (CategoryListItem item : items) {
            actualNames.add(item.getTitle());
        }

        return actualNames;
    }

    // List<FolderFileListItem>からタイトルリスト生成
    @NonNull
    public List<String> createFolderFileTitles(@NonNull List<FolderFileListItem> items) {
        List<String> actualNames = new ArrayList<>();
        for (FolderFileListItem item : items) {
            actualNames.add(item.getTitle());
        }

        return actualNames;
    }

    // Folder3-1に最大件数取得試験用のファイルを追加
    public final void addMaxFolderFileContents31(ContentManagerImpl contentManager, final String volumeId, final String mountPath) {
        List<FolderFileContent> folder31Entities = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            String folderFileName = "MaxTestFile" + i + ".mp3";
            String pathWithoutMountPath = "/Folder3/Folder3-1/MaxTestFile" + i + ".mp3";
            FolderFileContent content = new FolderFileContent(FolderFileKind.FILE, folderFileName, 1234567, 100, pathWithoutMountPath, mountPath + "/Folder3/Folder3-1"); // 44
            folder31Entities.add(content);
        }

        contentManager.addFolderFileContents(volumeId, folder31Entities, false);
    }
}
