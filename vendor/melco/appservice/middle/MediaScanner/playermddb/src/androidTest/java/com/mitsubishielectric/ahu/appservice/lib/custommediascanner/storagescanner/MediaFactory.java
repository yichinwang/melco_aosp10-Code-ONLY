/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.res.AssetManager;
import androidx.annotation.NonNull;
import android.util.Log;
import android.util.Pair;

import androidx.test.InstrumentationRegistry;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.exceptions.CannotReadException;
import org.jaudiotagger.audio.exceptions.CannotWriteException;
import org.jaudiotagger.audio.exceptions.InvalidAudioFrameException;
import org.jaudiotagger.audio.exceptions.ReadOnlyFileException;
import org.jaudiotagger.audio.wav.WavOptions;
import org.jaudiotagger.audio.wav.WavSaveOptions;
import org.jaudiotagger.audio.wav.WavSaveOrder;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.TagException;
import org.jaudiotagger.tag.TagOptionSingleton;
import org.jaudiotagger.tag.images.ArtworkFactory;

import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class MediaFactory {
    private final static String TAG = MediaFactory.class.getSimpleName();

    /**
     * テスト用のFolder/File構造を生成する.
     *
     * @param rootFolder Folder/File構造のROOT
     * @param mediaFilePathsWithMetaData 楽曲ファイルパスリスト
     * @param playlistPathsWithContentPaths Playlistファイルパスリスト
     * @param folderPaths フォルダパスリスト
     * @param otherFilePaths その他ファイルパスリスト
     */
    public static void createFolderFiles(@NonNull Path rootFolder,
                                         @NonNull List<Pair<Path, MetaData>> mediaFilePathsWithMetaData,
                                         @NonNull List<Pair<Path, List<Path>>> playlistPathsWithContentPaths,
                                         @NonNull List<Path> folderPaths,
                                         @NonNull List<Path> otherFilePaths) {
        // Rootフォルダが存在した場合、全て削除する
        if (Files.exists(rootFolder)) {
            deleteFolder(rootFolder);
        }

        // 末端がFolderのパスを構築する
        createFolders(rootFolder, folderPaths);
        // 末端が楽曲ファイルのパスを構築する
        createMediaFiles(rootFolder, mediaFilePathsWithMetaData);
        // 末端がPlaylistファイルのパスを構築する
        createPlaylistFiles(rootFolder, playlistPathsWithContentPaths);
        // 末端がその他ファイルのパスを構築する
        createOtherFiles(rootFolder, otherFilePaths);
    }

    /**
     * 末端がFolderのパスを構築する.
     *
     * @param rootFolder Folder/File構造のROOT
     * @param folderPaths フォルダパスリスト
     */
    private static void createFolders(@NonNull Path rootFolder,
                                      @NonNull List<Path> folderPaths) {
        // Folder作成
        for (Path folderPath : folderPaths) {
            File file = rootFolder.resolve(folderPath).toFile();
            if (!file.exists()) {
                if (!file.mkdirs()) {
                    Log.e(TAG, file.toString() + " could not be created.");
                }
            }
        }
    }

    /**
     * 末端がその他ファイルのパスを構築する.
     *
     * @param rootFolder Folder/File構造のROOT
     * @param otherFilePaths その他ファイルパスリスト
     */
    private static void createOtherFiles(@NonNull Path rootFolder,
                                         @NonNull List<Path> otherFilePaths) {
        // File作成
        for (Path filePath : otherFilePaths) {
            File file = rootFolder.resolve(filePath).toFile();
            // 事前に親フォルダを作成する
            File parentFolder = file.getParentFile();
            if (!parentFolder.exists()) {
                if (!parentFolder.mkdirs()) {
                    Log.e(TAG, parentFolder.toString() + " could not be created.");
                    continue;
                }
            }
            // 指定ファイルが存在しない場合のみ新規ファイル作成
            if (!file.exists()) {
                try {
                    if (!file.createNewFile()) {
                        Log.e(TAG, filePath.toString() + " could not be created.");
                    }
                } catch (IOException e) {
                    Log.e(TAG, e.getMessage());
                }
            }
        }
    }

    /**
     * 末端が楽曲ファイルのパスを構築する.
     *
     * @param rootFolder Folder/File構造のROOT
     * @param folderFilePathsWithMetaData 楽曲ファイルパスリスト
     */
    private static void createMediaFiles(@NonNull Path rootFolder,
                                         @NonNull List<Pair<Path, MetaData>> folderFilePathsWithMetaData) {
        // AlbumCoverArtフォルダが存在した場合、全て削除する
        Path albumCoverArtPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt");
        if (Files.exists(albumCoverArtPath)) {
            deleteFolder(albumCoverArtPath);
        }
        // AlbumCoverArtの元ファイル格納フォルダが存在した場合、全て削除する
        Path albumArtFolderPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile");
        if (Files.exists(albumArtFolderPath)) {
            deleteFolder(albumArtFolderPath);
        }
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", albumArtFolderPath.toString());

        // Folder/File構築
        for (Pair<Path, MetaData> folderFilePathWithMetaData : folderFilePathsWithMetaData) {
            Path folderFilePath = folderFilePathWithMetaData.first;
            // Fileの作成
            File file = rootFolder.resolve(folderFilePath).toFile();
            // 事前に親フォルダ作成
            File parentFolder = file.getParentFile();
            if (!parentFolder.exists()) {
                if (!parentFolder.mkdirs()) {
                    Log.e(TAG, parentFolder.toString() + " could not be created.");
                    continue;
                }
            }
            // 指定ファイルが存在しない場合のみ新規ファイル作成
            if (!file.exists()) {
                String suffix = ScanUtility.getSuffix(file.toString());
                copyFile("BaseContents/base." + suffix, file.getAbsolutePath());
                setMetaData(file, folderFilePathWithMetaData.second, albumArtFolderPath);
            }
        }
    }

    /**
     * 楽曲ファイルにMetaDataを設定する.
     *
     * @param file 楽曲ファイル
     * @param metaData MetaData
     * @param albumArtDir AlbumArtの元ファイル格納フォルダパス
     */
    private static void setMetaData(@NonNull File file,
                                    @NonNull MetaData metaData,
                                    @NonNull Path albumArtDir) {
        try {
            AudioFile audioFile = AudioFileIO.read(file);
            Tag tag = audioFile.getTag();
            tag.setField(FieldKey.ARTIST, metaData.getArtistName());
            tag.setField(FieldKey.ALBUM, metaData.getAlbumName());
            tag.setField(FieldKey.GENRE, metaData.getGenreName());
            tag.setField(FieldKey.TITLE, metaData.getTrackName());
            if (metaData.getTrackNumber().isEmpty()) {
                tag.deleteField(FieldKey.TRACK);
            } else {
                tag.setField(FieldKey.TRACK, metaData.getTrackNumber());
            }
            tag.setField(FieldKey.ALBUM_ARTIST, metaData.getAlbumArtistName());
//            tag.setField(FieldKey.COMPOSER, metaData.getComposerName());
//            tag.setField(FieldKey.YEAR, String.valueOf(metaData.getYear()));
            Path albumArtPath = Paths.get(albumArtDir.toString(), metaData.getCoverArtName());
            try {
                tag.setField(ArtworkFactory.createArtworkFromFile(albumArtPath.toFile()));
            } catch (UnsupportedOperationException e) {
                Log.e(TAG, e.getMessage());
            }
            audioFile.commit();
        } catch (CannotReadException
                | IOException
                | TagException
                | ReadOnlyFileException
                | InvalidAudioFrameException
                | CannotWriteException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    /**
     * 末端がPlaylistファイルのパスを構築する.
     *
     * @param rootFolder Folder/File構造のROOT
     * @param playlistPathsWithContentPaths Playlistファイルパスリスト
     */
    private static void createPlaylistFiles(@NonNull Path rootFolder,
                                            @NonNull List<Pair<Path, List<Path>>> playlistPathsWithContentPaths) {
        // Playlistの作成
        for (Pair<Path, List<Path>> playlistPathWithContentPaths : playlistPathsWithContentPaths) {
            Path playlistFilePath = playlistPathWithContentPaths.first;
            File file = rootFolder.resolve(playlistFilePath).toFile();
            // 事前に親フォルダ作成
            File parentFolder = file.getParentFile();
            if (!parentFolder.exists()) {
                if (!parentFolder.mkdirs()) {
                    Log.e(TAG, parentFolder.toString() + " could not be created.");
                    continue;
                }
            }
            // 指定ファイルが存在しない場合のみ新規ファイル作成
            if (!file.exists()) {
                try {
                    if (file.createNewFile()) {
                        // 拡張子でPlaylist種別を判定する
                        String suffix = ScanUtility.getSuffix(file.toString());
                        if (null != suffix) {
                            if (suffix.equalsIgnoreCase("m3u") || suffix.equalsIgnoreCase("m3u8")) {
                                createM3uPlaylist(file, playlistPathWithContentPaths.second);
                            } else if (suffix.equalsIgnoreCase("pls")) {
                                createPlsPlaylist(file, playlistPathWithContentPaths.second);
                            } else if (suffix.equalsIgnoreCase("wpl")) {
                                createWplPlaylist(file, playlistPathWithContentPaths.second);
                            } else if (suffix.equalsIgnoreCase("rmp")) {
                                createRmpPlaylist(file, playlistPathWithContentPaths.second);
                            }
                        }
                    } else {
                        Log.e(TAG, playlistPathWithContentPaths.toString() + " could not be created.");
                    }
                } catch (IOException e) {
                    Log.e(TAG, e.getMessage());
                }
            }
        }
    }

    /**
     * Playlistファイル(M3U/M3U8)を作成する.
     *
     * @param file Playlistファイルオブジェクト
     * @param playlistContentPaths Playlistコンテンツ
     */
    private static void createM3uPlaylist(File file, List<Path> playlistContentPaths) {
        try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter pw = new PrintWriter(bw)){

            for (Path playlistContentPath : playlistContentPaths) {
                pw.println(playlistContentPath.toString());
            }

        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    /**
     * Playlistファイル(PLS)を作成する.
     *
     * @param file Playlistファイルオブジェクト
     * @param playlistContentPaths Playlistコンテンツ
     */
    private static void createPlsPlaylist(File file, List<Path> playlistContentPaths) {
        try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter pw = new PrintWriter(bw)){

            pw.println("[playlist]");

            int index = 1;
            for (Path playlistContentPath : playlistContentPaths) {
                pw.print("File" + index + "=");
                pw.println(playlistContentPath.toString());
                index++;
            }

        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    /**
     * Playlistファイル()を作成する.
     *
     * @param file Playlistファイルオブジェクト
     * @param playlistContentPaths Playlistコンテンツ
     */
    private static void createWplPlaylist(File file, List<Path> playlistContentPaths) {
        try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter pw = new PrintWriter(bw)){

            pw.println("<?wpl version=\"1.0\"?>");
            pw.println("<smil>");
            pw.println("<head>");
            pw.println("</head>");
            pw.println("<body>");
            pw.println("<seq>");
            for (Path playlistContentPath : playlistContentPaths) {
                pw.print("<media src=\"");
                pw.print(playlistContentPath.toString());
                pw.println("\" />");
            }
            pw.println("</seq>");
            pw.println("</body>");
            pw.println("<smil>");
        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    /**
     * Playlistファイル(RMP)を作成する.
     *
     * @param file Playlistファイルオブジェクト
     * @param playlistContentPaths Playlistコンテンツ
     */
    private static void createRmpPlaylist(File file, List<Path> playlistContentPaths) {
        try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter pw = new PrintWriter(bw)){

            pw.println("<PACKAGE>");
            pw.print("<TARGET>");
            pw.print(file.getName().substring(0, file.getName().lastIndexOf('.')));
            pw.println("</TARGET>");
            pw.println("<TRACKLIST>");
            for (Path playlistContentPath : playlistContentPaths) {
                pw.println("<TRACK>");
                pw.print("<FILENAME>");
                pw.print(playlistContentPath.toString());
                pw.println("</FILENAME>");
                pw.println("</TRACK>");
            }
            pw.println("</TRACKLIST>");
            pw.println("</PACKAGE>");

        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    /**
     * assetsフォルダからファイルをコピーする.
     *
     * @param assetPath コピー元パス
     * @param to コピー先パス
     */
    static private void copyFile(String assetPath, String to) {
        Path path = Paths.get(to);
        if (!Files.exists(path.getParent())) {
            try {
                Files.createDirectories(path.getParent());
            } catch (IOException e) {
                Log.e(TAG, e.getMessage());
            }
        }

        AssetManager assetManager = InstrumentationRegistry.getContext().getAssets();
        try (BufferedInputStream input = new BufferedInputStream(assetManager.open(assetPath))) {
            Files.copy(input, Paths.get(to));
        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    /**
     * 指定フォルダを中身ごと削除する.
     *
     * @param path 削除フォルダのパス
     */
    static private void deleteFolder(Path path) {
        if (!Files.exists(path)) {
            return;
        }
        if (Files.isDirectory(path)) {
            String[] children = path.toFile().list();
            for (String child : children) {
                deleteFolder(Paths.get(path.toString(), child));
            }
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }
}
