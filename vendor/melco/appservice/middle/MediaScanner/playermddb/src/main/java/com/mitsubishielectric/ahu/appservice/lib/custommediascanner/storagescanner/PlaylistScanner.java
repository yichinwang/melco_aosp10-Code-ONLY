/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SC1;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.PinyinConverter;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.PlaylistFilePath;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.RegistResult;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;


/**
 * Playlistスキャンを行うクラス.
 */
class PlaylistScanner {

    private static final int TOTAL_AMOUNT_OF_FILES_PER_PLAYLIST = 1000;
    private static final int BOM_SIZE_UTF16 = 2;
    private static final int BOM_SIZE_UTF8 = 3;
    private static final int MAX_TOTAL_AMOUNT_OF_PLAYLIST =
        FolderFileScanner.MAX_TOTAL_AMOUNT_OF_PLAYLIST; // 1デバイスあたりの最大Playlist数
    private static final String PLAYLIST_WPL_PATH_TITLE = "smil/head/title";
    private static final String PLAYLIST_WPL_PATH_MEDIA = "smil/body/seq/media";
    private static final String PLAYLIST_RMP_PATH_TARGET = "package/target";
    private static final String PLAYLIST_RMP_PATH_FILENAME = "package/tracklist/track/filename";
    @NonNull private final ContentRegister mRegister;
    @NonNull private final String mUuid;
    @NonNull private final Charset mCharset;
    @NonNull private final String mMountPath;

    /**
     * コンストラクタ.
     *
     * @param contentRegister ContentRegisterのインスタンス
     * @param uuid            スキャン対象デバイスのUUID
     */
    PlaylistScanner(@NonNull ContentRegister contentRegister,
                    @NonNull String uuid,
                    @NonNull Charset charset,
                    @NonNull String mountPath) {
        mRegister = contentRegister;
        mUuid = uuid;
        mCharset = charset;
        mMountPath = mountPath;
    }

    /**
     * Playlistファイルの文字コード判定.
     * BOMありのUTFファイルの場合、BOMをスキップさせるため
     * InputStreamをBOMサイズ分だけ進める.
     *
     * @param playlistFile Playlist Fileオブジェクト
     * @return 文字コード + BOMサイズ
     */
    @Nullable private Pair<Charset, Integer> analyzeCharCode(@NonNull File playlistFile) {

        byte[] bomArray = new byte[3];
        try (InputStream is = new FileInputStream(playlistFile)) {
            int readLength = is.read(bomArray, 0, 3);
            if (readLength < -1) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                    "[StorageScanner] PlaylistScanner#analyzeCharCode Cannot read."));
                return null;
            }
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#analyzeCharCode " + e.getMessage()));
            return null;
        }

        if ((bomArray[0] == (byte) 0xEF) && (bomArray[1] == (byte) 0xBB) && (bomArray[2] == (byte) 0xBF)) {
            return new Pair<>(StandardCharsets.UTF_8, BOM_SIZE_UTF8);
        }
        if ((bomArray[0] == (byte) 0xFE) && bomArray[1] == (byte) 0xFF) {
            return new Pair<>(StandardCharsets.UTF_16BE, BOM_SIZE_UTF16);
        }
        if ((bomArray[0] == (byte) 0xFF) && bomArray[1] == (byte) 0xFE) {
            return new Pair<>(StandardCharsets.UTF_16LE, BOM_SIZE_UTF16);
        }
        return new Pair<>(mCharset, 0);
    }

    /**
     * PLSフォーマットのPlaylistスキャンを行う.
     *
     * @param playlistFile     スキャン対象のPlaylistファイル
     * @param playlistName     スキャン結果のPlaylist名
     * @param playlistContents スキャン結果のPlaylistエントリ
     * @return 成功/失敗
     */
    private boolean scanPlsPlaylist(@NonNull File playlistFile,
                                    @NonNull StringBuffer playlistName,
                                    @NonNull ArrayList<Long> playlistContents) {
        // ファイル名をPlaylist名として扱う
        String fileName = playlistFile.getName();
        playlistName.append(fileName, 0, fileName.lastIndexOf('.'));

        Pair<Charset, Integer> charSetBomSizePair = analyzeCharCode(playlistFile);
        if (null == charSetBomSizePair) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanPlsPlaylist Unknown Char Code"));
            return false;
        }
        Charset charset = charSetBomSizePair.first;
        int bomSize = charSetBomSizePair.second;

        MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
            + " PlaylistScanner#scanRmpPlaylist Charset").s10(charset.name()).i4(bomSize));

        try (InputStream inputStream = new FileInputStream(playlistFile)) {
            long skip = inputStream.skip(bomSize);
            if (skip != bomSize) {
                return false;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charset));
            return parsePlsPlaylist(playlistFile, playlistContents, reader);
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner] PlaylistScanner#scanPlsPlaylist Open Failed "
                + e.getMessage()));
            return false;
        }
    }

    /**
     * PLSフォーマットPlaylistの解析.
     *
     * @param playlistFile     解析対象PlaylistのFileオブジェクト
     * @param playlistContents 解析して得たPlaylistエントリリスト
     * @param reader           Playlist File Reader
     * @return 成功/失敗
     */
    private boolean parsePlsPlaylist(@NonNull File playlistFile,
                                     @NonNull ArrayList<Long> playlistContents,
                                     @NonNull BufferedReader reader) {
        try {
            String line;
            // "[playlist]"が記載されている行まで読み進める
            while ((line = reader.readLine()) != null) {
                if (Thread.currentThread().isInterrupted()) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                        + "PlaylistScanner#parsePlsPlaylist Scan canceled"));
                    return false;
                }
                if (line.trim().equalsIgnoreCase("[playlist]")) {
                    break;
                }
            }

            // ”FILE=”で始まる行のそれ以降の文字列をPlaylistエントリとして扱う
            while ((line = reader.readLine()) != null) {
                if (Thread.currentThread().isInterrupted()) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                        + "PlaylistScanner#parsePlsPlaylist Scan canceled"));
                    return false;
                }
                if (!line.trim().matches("[Ff][Ii][Ll][Ee].*=.*")) {
                    continue;
                }

                String[] parsedLine = line.trim().split("=", 2);

                // "FILE="以降が空の場合、Playlistエントリから除外する
                if (parsedLine[1].trim().isEmpty()) {
                    continue;
                }
                String absolutePath = toAbsolutePathFromRelativePath(playlistFile.getParent(), parsedLine[1].trim());

                // DB未登録のPlaylistエントリを除外する
                String filePathWithoutMountPath;
                if (absolutePath.startsWith(mMountPath)) {
                    filePathWithoutMountPath = absolutePath.replaceFirst(mMountPath, "");
                } else {
                    filePathWithoutMountPath = absolutePath;
                }
                long trackId = mRegister.findTrackIdByFilePathWithoutMountPath(mUuid, filePathWithoutMountPath);
                if (0 == trackId) {
                    continue;
                }

                playlistContents.add(trackId);
                if (playlistContents.size() == TOTAL_AMOUNT_OF_FILES_PER_PLAYLIST) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
                        + " PlaylistScanner#parsePlsPlaylist Max number of entries reached"));
                    return true;
                }
            }
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanPlsPlaylist Read Failed" + e.getMessage()));
            return false;
        } catch (OutOfMemoryError e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanM3uPlaylist Out of Memory Error"
                    + e.getMessage()));
            return false;
        }
        return true;
    }

    /**
     * M3UフォーマットのPlaylistスキャンを行う.
     *
     * @param playlistFile     Playlist名称
     * @param playlistContents Playlistに含まれるエントリ
     * @return Success/Failure
     */
    private boolean scanM3uPlaylist(@NonNull File playlistFile,
                                    @NonNull StringBuffer playlistName,
                                    @NonNull ArrayList<Long> playlistContents) {
        Pair<Charset, Integer> charSetBomSizePair = analyzeCharCode(playlistFile);
        if (null == charSetBomSizePair) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanPlsPlaylist Unknown Char Code"));
            return false;
        }
        Charset charset = charSetBomSizePair.first;
        int bomSize = charSetBomSizePair.second;
        MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
            + " PlaylistScanner#scanRmpPlaylist Charset").s10(charset.name()).i4(bomSize));

        try (InputStream inputStream = new FileInputStream(playlistFile)) {
            long skip = inputStream.skip(bomSize);
            if (skip != bomSize) {
                return false;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charset));
            return parseM3uPlaylist(playlistFile, playlistName, playlistContents, reader);
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanM3uPlaylist Open Failed "
                    + e.getMessage()));
            return false;
        }
    }

    /**
     * M3U8フォーマットのPlaylistスキャンを行う.
     *
     * @param playlistFile     Playlist名称
     * @param playlistContents Playlistに含まれるエントリ
     * @return Success/Failure
     */
    private boolean scanM3u8Playlist(@NonNull File playlistFile,
                                     @NonNull StringBuffer playlistName,
                                     @NonNull ArrayList<Long> playlistContents) {
        Pair<Charset, Integer> charSetBomSizePair = analyzeCharCode(playlistFile);
        if (null == charSetBomSizePair) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanPlsPlaylist Unknown Char Code"));
            return false;
        }
        Charset charset = charSetBomSizePair.first;
        int bomSize = charSetBomSizePair.second;
        MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
            + " PlaylistScanner#scanRmpPlaylist Charset").s10(charset.name()).i4(bomSize));

        // UTF16ファイルは除外する
        if ((StandardCharsets.UTF_16BE == charset) || (StandardCharsets.UTF_16LE == charset)) {
            if (BOM_SIZE_UTF16 == bomSize) {
                return false;
            }
        }

        try (InputStream inputStream = new FileInputStream(playlistFile)) {
            long skip = inputStream.skip(bomSize);
            if (skip != bomSize) {
                return false;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            return parseM3uPlaylist(playlistFile, playlistName, playlistContents, reader);
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner] PlaylistScanner#scanM3uPlaylist Open Failed "
                + e.getMessage()));
            return false;
        }
    }

    /**
     * M3UフォーマットPlaylistの解析.
     *
     * @param playlistFile     解析対象PlaylistのFileオブジェクト
     * @param playlistName     解析対象Playlist名
     * @param playlistContents 解析して得たPlaylistエントリリスト
     * @param reader           Playlist File Reader
     * @return 成功/失敗
     */
    private boolean parseM3uPlaylist(@NonNull File playlistFile,
                                     @NonNull StringBuffer playlistName,
                                     @NonNull ArrayList<Long> playlistContents,
                                     @NonNull BufferedReader reader) {
        // ファイル名をPlaylist名として扱う
        String fileName = playlistFile.getName();
        playlistName.append(fileName, 0, fileName.lastIndexOf('.'));

        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (Thread.currentThread().isInterrupted()) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                        + "PlaylistScanner#parseM3uPlaylist Scan canceled"));
                    return false;
                }
                // "#"で始まる行はコメントとして除外する
                if (line.trim().startsWith("#")) {
                    continue;
                }
                // 空行は除外する
                if (line.trim().isEmpty()) {
                    continue;
                }

                String absolutePath = toAbsolutePathFromRelativePath(playlistFile.getParent(), line.trim());
                String filePathWithoutMountPath;
                if (absolutePath.startsWith(mMountPath)) {
                    filePathWithoutMountPath = absolutePath.replaceFirst(mMountPath, "");
                } else {
                    filePathWithoutMountPath = absolutePath;
                }
                // DB未登録のPlaylistエントリを除外する
                long trackId = mRegister.findTrackIdByFilePathWithoutMountPath(mUuid, filePathWithoutMountPath);
                if (0 == trackId) {
                    continue;
                }

                playlistContents.add(trackId);
                if (TOTAL_AMOUNT_OF_FILES_PER_PLAYLIST == playlistContents.size()) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
                        + " PlaylistScanner#parseM3uPlaylist Max number of entries reached"));
                    return true;
                }
            }
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner] PlaylistScanner#scanM3uPlaylist Read Failed "
                + e.getMessage()));
            return false;
        } catch (OutOfMemoryError e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanM3uPlaylist Out of Memory Error"
                    + e.getMessage()));
            return false;
        }

        return true;
    }

    /**
     * WPLフォーマットのPlaylistスキャンを行う.
     *
     * @param playlistFile     Playlist名称
     * @param playlistContents Playlistに含まれるエントリ
     * @return Success/Failure
     */
    private boolean scanWplPlaylist(@NonNull final File playlistFile,
                                    @NonNull final StringBuffer playlistName,
                                    @NonNull final ArrayList<Long> playlistContents) {
        Pair<Charset, Integer> charsetBomSizePair = analyzeCharCode(playlistFile);
        if (null == charsetBomSizePair) {
            return false;
        }
        Charset charset = charsetBomSizePair.first;
        int bomSize = charsetBomSizePair.second;
        MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
            + " PlaylistScanner#scanRmpPlaylist Charset").s10(charset.name()).i4(bomSize));

        // UTF16ファイルは除外する
        if ((StandardCharsets.UTF_16BE == charset) || (StandardCharsets.UTF_16LE == charset)) {
            if (BOM_SIZE_UTF16 == bomSize) {
                return false;
            }
        }

        try (InputStream inputStream = new FileInputStream(playlistFile)) {
            // BOMのサイズ分だけSkipしておく
            long skip = inputStream.skip(bomSize);
            if (skip != bomSize) {
                return false;
            }
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser xpp = factory.newPullParser();
            xpp.setInput(inputStream, StandardCharsets.UTF_8.name());
            return parseWplPlaylist(playlistFile, playlistName, playlistContents, xpp);
        } catch (XmlPullParserException | IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanWplPlaylist " + e.getMessage()));
            return false;
        } catch (OutOfMemoryError e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#scanWplPlaylist Out of Memory Error"
                    + e.getMessage()));
            return false;
        }
    }

    /**
     * WPL Playlist解析.
     *
     * @param playlistFile     解析対象PlaylistのFileオブジェクト
     * @param playlistName     解析対象Playlist名
     * @param playlistContents 解析して得たPlaylistエントリリスト
     * @param parser           XmlPullParser
     * @return 成功/失敗
     * @throws XmlPullParserException Parse例外
     * @throws IOException            IO例外
     */
    private boolean parseWplPlaylist(@NonNull final File playlistFile,
                                     @NonNull StringBuffer playlistName,
                                     @NonNull ArrayList<Long> playlistContents,
                                     @NonNull XmlPullParser parser) throws XmlPullParserException, IOException {
        List<String> path = new ArrayList<>();
        int eventType = parser.getEventType();
        if (XmlPullParser.START_DOCUMENT != eventType) {
            return false;
        }
        while (parser.next() != XmlPullParser.END_DOCUMENT) {

            if (Thread.currentThread().isInterrupted()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                    + "PlaylistScanner#parseWplPlaylist Scan canceled"));
                return false;
            }

            if (parser.getEventType() == XmlPullParser.START_TAG) {
                String name = parser.getName();
                path.add(name);
                String currentPath = String.join("/", path);
                if (currentPath.equalsIgnoreCase(PLAYLIST_WPL_PATH_TITLE)) {
                    boolean ret = readTitle(playlistName, parser);
                    if (!ret) {
                        return false;
                    }
                }
                if (currentPath.equalsIgnoreCase(PLAYLIST_WPL_PATH_MEDIA)) {
                    boolean ret = readMedia(playlistFile, playlistContents, parser);
                    if (!ret) {
                        return false;
                    }
                    if (TOTAL_AMOUNT_OF_FILES_PER_PLAYLIST == playlistContents.size()) {
                        MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
                            + " PlaylistScanner#parseWplPlaylist Max number of entries reached"));
                        return true;
                    }
                }
            } else if (parser.getEventType() == XmlPullParser.END_TAG) {
                path.remove(path.size() - 1);
            }
        }
        return true;
    }

    /**
     * WPL Playlist titleタグ解析.
     *
     * @param playlistName 解析対象Playlist名
     * @param parser       XmlPullParser
     * @return 成功/失敗
     * @throws XmlPullParserException Parse例外
     * @throws IOException            IO例外
     */
    private boolean readTitle(@NonNull StringBuffer playlistName,
                              @NonNull XmlPullParser parser) throws XmlPullParserException, IOException {
        playlistName.append(readText(parser));
        return true;
    }

    /**
     * TEXT読み込み.
     *
     * @param parser XmlPullParser
     * @return TEXT
     * @throws IOException            IO例外
     * @throws XmlPullParserException XML例外
     */
    private String readText(XmlPullParser parser) throws IOException, XmlPullParserException {
        String result = "";
        if (parser.next() == XmlPullParser.TEXT) {
            result = parser.getText();
        }
        return result;
    }

    /**
     * WPL Playlist mediaタグ解析.
     *
     * @param playlistFile     解析対象PlaylistのFileオブジェクト
     * @param playlistContents 解析して得たPlaylistエントリリスト
     * @param parser           XmlPullParser
     * @return 成功/失敗
     */
    private boolean readMedia(@NonNull final File playlistFile,
                              @NonNull ArrayList<Long> playlistContents,
                              @NonNull XmlPullParser parser) {
        if (Thread.currentThread().isInterrupted()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                + "PlaylistScanner#readMedia Scan canceled"));
            return false;
        }

        // DB未登録のPlaylistエントリを除外する.
        String attribute = parser.getAttributeValue(null, "src");
        String absolutePath = toAbsolutePathFromRelativePath(playlistFile.getParent(), attribute.trim());
        String filePathWithoutMountPath;
        if (absolutePath.startsWith(mMountPath)) {
            filePathWithoutMountPath = absolutePath.replaceFirst(mMountPath, "");
        } else {
            filePathWithoutMountPath = absolutePath;
        }
        long trackId = mRegister.findTrackIdByFilePathWithoutMountPath(mUuid, filePathWithoutMountPath);
        if (0 == trackId) {
            return true;
        }

        playlistContents.add(trackId);
        return true;
    }

    /**
     * RMPフォーマットのPlaylistスキャンを行う.
     *
     * @param playlistFile     Playlist名称
     * @param playlistContents Playlistに含まれるエントリ
     * @return Success/Failure
     */
    private boolean scanRmpPlaylist(@NonNull final File playlistFile,
                                    @NonNull final StringBuffer playlistName,
                                    @NonNull final ArrayList<Long> playlistContents) {
        Pair<Charset, Integer> charsetBomSizePair = analyzeCharCode(playlistFile);
        if (null == charsetBomSizePair) {
            return false;
        }
        Charset charset = charsetBomSizePair.first;
        int bomSize = charsetBomSizePair.second;
        MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
            + " PlaylistScanner#scanRmpPlaylist Charset").s10(charset.name()).i4(bomSize));

        // UTF16ファイルは除外する
        if ((StandardCharsets.UTF_16BE == charset) || (StandardCharsets.UTF_16LE == charset)) {
            if (BOM_SIZE_UTF16 == bomSize) {
                return false;
            }
        }

        try (InputStream inputStream = new FileInputStream(playlistFile)) {
            // BOMのサイズ分だけSkipしておく
            long skip = inputStream.skip(bomSize);
            if (skip != bomSize) {
                return false;
            }

            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser xpp = factory.newPullParser();
            xpp.setInput(inputStream, StandardCharsets.UTF_8.name());
            return parseRmpPlaylist(playlistFile, playlistName, playlistContents, xpp);
        } catch (XmlPullParserException | IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Error]"
                + " PlaylistScanner#scanRmpPlaylist " + e.getMessage())
                .s10(playlistFile.getName()));
            return false;
        } catch (OutOfMemoryError e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                "[StorageScanner] PlaylistScanner#readWplPlaylist Out of Memory Error"
                    + e.getMessage()));
            return false;
        }
    }

    /**
     * WPL Playlist解析.
     *
     * @param playlistFile     解析対象PlaylistのFileオブジェクト
     * @param playlistName     解析対象Playlist名
     * @param playlistContents 解析して得たPlaylistエントリリスト
     * @param parser           XmlPullParser
     * @return 成功/失敗
     * @throws XmlPullParserException Parse例外
     * @throws IOException            IO例外
     */
    private boolean parseRmpPlaylist(@NonNull final File playlistFile,
                                     @NonNull StringBuffer playlistName,
                                     @NonNull ArrayList<Long> playlistContents,
                                     @NonNull XmlPullParser parser) throws XmlPullParserException, IOException {
        List<String> path = new ArrayList<>();
        int eventType = parser.getEventType();
        if (XmlPullParser.START_DOCUMENT != eventType) {
            return false;
        }
        while (parser.next() != XmlPullParser.END_DOCUMENT) {

            if (Thread.currentThread().isInterrupted()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                    + "PlaylistScanner#parseRmpPlaylist Scan canceled"));
                return false;
            }

            if (parser.getEventType() == XmlPullParser.START_TAG) {
                String name = parser.getName();
                path.add(name);
                String currentPath = String.join("/", path);
                if (currentPath.equalsIgnoreCase(PLAYLIST_RMP_PATH_TARGET)) {
                    boolean ret = readTarget(playlistName, parser);
                    if (!ret) {
                        return false;
                    }
                }
                if (currentPath.equalsIgnoreCase(PLAYLIST_RMP_PATH_FILENAME)) {
                    boolean ret = readFileName(playlistFile, playlistContents, parser);
                    if (!ret) {
                        return false;
                    }
                    if (TOTAL_AMOUNT_OF_FILES_PER_PLAYLIST == playlistContents.size()) {
                        MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
                            + " PlaylistScanner#parseRmpPlaylist Max number of entries reached"));
                        return true;
                    }
                }
            } else if (parser.getEventType() == XmlPullParser.END_TAG) {
                path.remove(path.size() - 1);
            }
        }
        return true;
    }

    /**
     * WPL Playlist targetタグ解析.
     *
     * @param playlistName 解析対象Playlist名
     * @param parser       XmlPullParser
     * @return 成功/失敗
     * @throws XmlPullParserException Parse例外
     * @throws IOException            IO例外
     */
    private boolean readTarget(@NonNull StringBuffer playlistName,
                               @NonNull XmlPullParser parser) throws XmlPullParserException, IOException {
        playlistName.append(readText(parser));
        return true;
    }

    /**
     * WPL Playlist filenameタグ解析.
     *
     * @param playlistFile     解析対象PlaylistのFileオブジェクト
     * @param playlistContents 解析して得たPlaylistエントリリスト
     * @param parser           XmlPullParser
     * @return 成功/失敗
     * @throws XmlPullParserException Parse例外
     * @throws IOException            IO例外
     */
    private boolean readFileName(@NonNull final File playlistFile,
                                 @NonNull ArrayList<Long> playlistContents,
                                 @NonNull XmlPullParser parser) throws XmlPullParserException, IOException {
        if (Thread.currentThread().isInterrupted()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug] "
                + "PlaylistScanner#readFileName Scan canceled"));
            return false;
        }
        String fileName = readText(parser);

        String absolutePath = toAbsolutePathFromRelativePath(playlistFile.getParent(), fileName.trim());
        String filePathWithoutMountPath;
        if (absolutePath.startsWith(mMountPath)) {
            filePathWithoutMountPath = absolutePath.replaceFirst(mMountPath, "");
        } else {
            filePathWithoutMountPath = absolutePath;
        }
        long trackId = mRegister.findTrackIdByFilePathWithoutMountPath(mUuid, filePathWithoutMountPath);
        if (0 == trackId) {
            return true;
        }

        playlistContents.add(trackId);
        return true;
    }

    /**
     * 相対パスを絶対パスに変換する.
     *
     * @param parentPath   親フォルダパス
     * @param relativePath 相対パス
     * @return 絶対パス
     */
    private @NonNull String toAbsolutePathFromRelativePath(@NonNull String parentPath, @NonNull String relativePath) {
        // Unixパス形式に変換
        String convPath = convertPathFormatIfNeeded(relativePath);

        String tempPath;
        if (convPath.startsWith("/")) {
            tempPath = mMountPath + convPath;
        } else {
            tempPath = parentPath + "/" + convPath;
        }

        String absolutePath = "";
        try {
            absolutePath = Paths.get(tempPath).toRealPath(LinkOption.NOFOLLOW_LINKS).toString();
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Error]"
                + " PlaylistScanner#toAbsolutePathFromRelativePath This file does not exist")
                .s10(relativePath));
        } catch (InvalidPathException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Error]"
                + " InvalidPathException: PlaylistScanner#toAbsolutePathFromRelativePath This file does not exist")
                .s10(relativePath));
        }
        return absolutePath;
    }

    /**
     * Windowsのパス形式を、Unixのパス形式に変換する.
     *
     * @param path 変換元パス
     * @return 変換先パス
     */
    private @NonNull String convertPathFormatIfNeeded(@NonNull String path) {
        // ドライブレターから始まるパス(Ex. C:\)を"/"に変換する
        String convPath = path.replaceAll("\\A[a-zA-Z]:\\\\", File.separator);

        // すべての"\"を"/"に変換する
        convPath = convPath.replaceAll("\\\\", File.separator);

        return convPath;
    }

    /**
     * Playlistスキャンの制御を行う.
     *
     * @return 成功(SUCCEED)/失敗(その他)
     */
    private @ScanResult int scan() {

        //PlaylistFileDaoよりファイル取得
        List<PlaylistFilePath> playlistFilePaths =
            mRegister.findFilePathsListForPlaylistScan(mUuid, 0, MAX_TOTAL_AMOUNT_OF_PLAYLIST);

        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][IF:IN] PlaylistScanner#scan Playlist file num=")
            .i1((byte) playlistFilePaths.size()));

        for (PlaylistFilePath filePath : playlistFilePaths) {

            File item = new File(filePath.getPath());

            String suffix = ScanUtility.getSuffix(item.getName());
            if (suffix == null) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Error]"
                    + " PlaylistScanner#scan No suffix"));
                continue;
            }

            boolean ret = false;
            ArrayList<Long> playlistContents = new ArrayList<>(TOTAL_AMOUNT_OF_FILES_PER_PLAYLIST);
            StringBuffer playlistName = new StringBuffer();
            if (suffix.equalsIgnoreCase("pls")) {
                ret = scanPlsPlaylist(item, playlistName, playlistContents);
            } else if (suffix.equalsIgnoreCase("m3u")) {
                ret = scanM3uPlaylist(item, playlistName, playlistContents);
            } else if (suffix.equalsIgnoreCase("m3u8")) {
                ret = scanM3u8Playlist(item, playlistName, playlistContents);
            } else if (suffix.equalsIgnoreCase("wpl")) {
                ret = scanWplPlaylist(item, playlistName, playlistContents);
            } else if (suffix.equalsIgnoreCase("rmp")) {
                ret = scanRmpPlaylist(item, playlistName, playlistContents);
            }

            if (!ret || playlistContents.isEmpty()) {
                if (Thread.currentThread().isInterrupted()) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][Debug]"
                        + " PlaylistScanner#scan Scan canceled"));
                    return ScanResult.SCAN_STOP;
                }
                continue;
            }

            if (0 == playlistName.length()) {
                // ファイル名をPlaylist名として扱う
                String fileName = item.getName();
                playlistName.append(fileName, 0, fileName.lastIndexOf('.'));
            }

            String name = playlistName.toString();
            String pinyinFull = null;
            String pinyinInitial = null;
            if (Destination.forChina()) {
                PinyinConverter.Pinyin pyTrack = PinyinConverter.convertToPinyin(name);
                pinyinFull = pyTrack.mPinyinFull;
                pinyinInitial = pyTrack.mPinyinInitial;
            }
            int addResult = mRegister.addPlaylistContent(
                mUuid,
                name,
                pinyinFull,
                pinyinInitial,
                playlistContents,
                filePath.getId(),
                filePath.getDiffScanStatus());
            if (RegistResult.FAILED == addResult) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][ERROR]"
                    + " PlaylistScanner#scan DB error occurred"));
                return ScanResult.DB_ERROR;
            } else if (RegistResult.MAX_MDDB_DATA == addResult) {
                // MDDB容量オーバーで削除するMDDBがない場合
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[PlaylistScanner][Debug] "
                    + "PlaylistScanner#scan Max MDDB Data"));
                return ScanResult.MAX_MDDB_DATA;
            }

        }
        return ScanResult.SUCCEED;
    }

    /**
     * Playlistスキャン実行.
     */
    @ScanResult
    int execute() {
        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1,
            "[StorageScanner][IF:IN] PlaylistScanner#execute start @WorkerThread")
            .s10(mUuid));

        // フォルダファイルスキャンの実施
        @ScanResult int ret = scan();

        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][IF:OUT] PlaylistScanner#execute end @WorkerThread")
            .i1((byte) ret));

        return ret;
    }
}
