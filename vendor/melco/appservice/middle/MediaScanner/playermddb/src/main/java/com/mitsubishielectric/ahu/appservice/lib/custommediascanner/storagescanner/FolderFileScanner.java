/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SC1;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileContent;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.RegistResult;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * フォルダファイルスキャンを行うクラス.
 */
class FolderFileScanner {
    static final int MAX_TOTAL_AMOUNT_OF_PLAYLIST = 100; // 1デバイスあたりの最大Playlist数
    private static final int MAX_FOLDER_HIERARCHY = 8; // 最大フォルダ階層数
    private static final int MAX_USB_TOTAL_AMOUNT_OF_FOLDERS = 5000; // 1デバイスあたりの最大フォルダ数
    private static final int MAX_USB_TOTAL_AMOUNT_OF_FILES = 20000; // 1デバイスあたりの最大ファイル数
    private static final int INSERT_NUM_PER_ONCE = 100;

    /* TODO: 最大文字数に関しては、田電にQA中 */
    private static final int MAX_CHARACTER_OF_FOLDER = 510; // 最大フォルダ文字数
    private static final int MAX_CHARACTER_OF_FILE = 510; // 最大ファイル文字数
    @NonNull
    private final ContentRegister mContentRegister; // DB登録用インタフェース
    @NonNull
    private final String mUuid; // スキャン対象デバイスのUUID
    @NonNull
    private final String mMountPath; // スキャン対象デバイスのマウントパス
    private int mAnalyzedFolderCount = 0; // DB登録 フォルダ数
    private int mAnalyzedFileCount = 0; // DB登録 ファイル数

    /* TODO: スキャン1で取得したPlaylistの使用方法に関しては、Period2で検討する。 */
    private List<File> mAnalyzedPlaylists = new ArrayList<>(MAX_TOTAL_AMOUNT_OF_PLAYLIST); // スキャン1完了 Playlist
    private List<FolderFileContent> mScannedFilesBuffer = new ArrayList<>(INSERT_NUM_PER_ONCE); // スキャン済みファイルのバッファ

    //DB登録済みフォルダリスト
    private Set<String> mRegisterFolderPathList = new HashSet<>();

    /**
     * コンストラクタ.
     *
     * @param contentRegister DB登録用オブジェクト非{@code null}。
     * @param uuid            スキャン対象のデバイスのUUID非{@code null}。
     * @param mountPath       スキャン対象のデバイスのマウントパス非{@code null}。
     */
    FolderFileScanner(@NonNull ContentRegister contentRegister,
                      @NonNull String uuid,
                      @NonNull String mountPath) {
        mContentRegister = contentRegister;
        mUuid = uuid;
        mMountPath = mountPath;
    }

    /**
     * スキャン対象のフォルダか判定する.
     *
     * @param folder 　判定対象のfolder
     * @return true(DB登録対象)/false(非DB登録対象)
     */
    private boolean isTargetOfFolderScan(@NonNull File folder) {
        if (folder.isHidden()) {
            return false;
        }

        return folder.getName().length() <= MAX_CHARACTER_OF_FOLDER;
    }

    /**
     * スキャン対象のPlaylistファイルか判定する.
     *
     * @param file 判定対象のfile
     * @return true(DB登録対象)/false(非DB登録対象)
     */
    private boolean isTargetOfPlaylistScan(@NonNull File file) {
        if (file.isHidden()) {
            return false;
        }

        String suffix = ScanUtility.getSuffix(file.getName());
        if (suffix == null) {
            return false;
        }

        return suffix.equalsIgnoreCase("pls")
            || suffix.equalsIgnoreCase("m3u")
            || suffix.equalsIgnoreCase("m3u8")
            || suffix.equalsIgnoreCase("wpl")
            || suffix.equalsIgnoreCase("rmp");
    }

    /**
     * 最大スキャンフォルダ・ファイル数に到達したか判定する.
     *
     * @return true(フォルダまたはファイルの登録数が最大以上)/false(フォルダおよびファイルの登録数が最大未満)
     */
    private boolean isMaxAmountOfFolderFile() {
        return (mAnalyzedFolderCount >= MAX_USB_TOTAL_AMOUNT_OF_FOLDERS)
            || (mAnalyzedFileCount >= MAX_USB_TOTAL_AMOUNT_OF_FILES);
    }

    /**
     * 1フォルダ配下全体のスキャンを行う.(再帰関数)
     * スキャン処理手順
     * 音楽ファイルがあるフォルダのみ登録する.
     * そのために、ファイル登録時に親フォルダを一括して登録する.
     *
     * @param hierarchy 階層番号(0オリジン)
     * @param dirPath   ディレクトリパス
     * @return 成否
     */
    @ScanResult
    private int scan(int hierarchy, String dirPath) {
        if (hierarchy >= MAX_FOLDER_HIERARCHY) {
            return ScanResult.SUCCEED;
        }
        File dir = new File(dirPath);        //listFilesメソッドを使用して一覧を取得する
        File[] fileList = null;
        if (dir.exists()) {
            fileList = dir.listFiles();
        }
        if (fileList == null) {
            return ScanResult.SUCCEED;
        }

        ArrayList<String> recursionFolders = new ArrayList<>(INSERT_NUM_PER_ONCE); // 再帰処理用ディレクトリパスリスト

        //親フォルダ登録処理実施済みフラグ
        boolean isRegisterParentFolder = false;

        for (File item : fileList) {
            if (Thread.currentThread().isInterrupted()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug] "
                    + "FolderFileScanner#scan Scan canceled"));
                return ScanResult.SCAN_STOP;
            }

            if (isMaxAmountOfFolderFile()) {
                break;
            }

            @FolderFileKind int folderFileKind = FolderFileKind.FOLDER;
            if (item.isDirectory()) {
                if (!isTargetOfFolderScan(item)) {
                    continue;
                }

                recursionFolders.add(item.getPath());

                //フォルダ解析数はDB登録時にカウントアップする
                //フォルダ情報はファイルが存在する場合に登録するため
                //ここではループの先頭に戻る
                continue;

            } else if (item.isFile()) {
                folderFileKind = FolderFileKind.FILE;
                if (isTargetOfPlaylistScan(item)) {
                    if (mAnalyzedPlaylists.size() < MAX_TOTAL_AMOUNT_OF_PLAYLIST) {
                        mAnalyzedPlaylists.add(item);
                    }
                    continue;
                }

                if (!ScanUtility.isTargetOfAudioFileScan(item)) {
                    continue;
                }

                mAnalyzedFileCount++;

            } else {
                /* 存在しないパス */
                continue;
            }

            //親フォルダ登録処理未実施
            if (!isRegisterParentFolder) {
                //親フォルダの情報をDB登録
                @ScanResult int addRet = addParentFolderInfo(item.getPath(), hierarchy);
                isRegisterParentFolder = true;
                if (ScanResult.SUCCEED != addRet) {
                    return addRet;
                }
            }

            String pathWithoutMountPath = item.getPath().replace(mMountPath, "");
            FolderFileContent.Builder builder = new FolderFileContent.Builder();
            FolderFileContent folderFileContent = builder
                .folderFileKind(folderFileKind)
                .folderFileName(item.getName())
                .modDate(item.lastModified())
                .fileSize(item.length())
                .pathWithoutMountPath(pathWithoutMountPath)
                .parentPath(dirPath).build();

            /* 解析結果をDBに登録 */
            boolean isContentNumLimit = isMaxAmountOfFolderFile();
            int ret = addFolderFileContentBuffered(folderFileContent, isContentNumLimit);
            if (isContentNumLimit) {
                return ScanResult.MAX_SCAN_CONTENTS;
            }
            if (ret == RegistResult.FAILED) {
                return ScanResult.DB_ERROR;
            } else if (ret == RegistResult.MAX_MDDB_DATA) {
                // MDDB容量オーバーで削除するMDDBがない場合
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug] "
                    + "FolderFileScanner#scan Max MDDB Data"));
                return ScanResult.MAX_MDDB_DATA;
            }
        }

        /* フォルダを再帰的に解析 */
        for (String path : recursionFolders) {
            @ScanResult int ret = scan(hierarchy + 1, path);
            if (ret != ScanResult.SUCCEED) {
                return ret;
            }
        }

        return ScanResult.SUCCEED;
    }

    /**
     * File登録.
     * 登録対象のFileをバッファに溜めておき、一定数以上溜まったら登録する
     *
     * @param folderFileContent Folder/Fileコンテンツ
     * @param isContentNumLimit 最大スキャンフォルダ・ファイル数に到達したか
     * @return 登録結果
     */
    private int addFolderFileContentBuffered(
        FolderFileContent folderFileContent,
        boolean isContentNumLimit) {
        /* DB登録 */
        mScannedFilesBuffer.add(folderFileContent);
        @RegistResult int result = RegistResult.SUCCESS;
        if (INSERT_NUM_PER_ONCE <= mScannedFilesBuffer.size()) {
            result = mContentRegister.addFolderFileContents(
                mUuid,
                mScannedFilesBuffer,
                isContentNumLimit);
            mScannedFilesBuffer.clear();
        }
        return result;
    }

    /**
     * Folder/File登録.
     *
     * @param scannedFolderFiles Folder/Fileコンテンツ
     * @param isContentNumLimit  最大スキャンフォルダ・ファイル数に到達したか
     * @return
     */
    private int addFolderFileContents(
        List<FolderFileContent> scannedFolderFiles,
        boolean isContentNumLimit) {
        /* DB登録 */
        @RegistResult int result = mContentRegister.addFolderFileContents(
            mUuid,
            scannedFolderFiles,
            isContentNumLimit);
        scannedFolderFiles.clear();
        return result;
    }


    /**
     * File登録.
     *
     * @return 登録結果
     */
    private Integer addPlaylistFileContent() {
        if (mAnalyzedPlaylists.isEmpty()) {
            return ScanResult.SUCCEED;
        }

        boolean ret = mContentRegister.addPlaylistFileContent(mUuid, mAnalyzedPlaylists);
        if (ret) {
            return ScanResult.SUCCEED;
        } else {
            return ScanResult.DB_ERROR;
        }
    }


    /**
     * 親フォルダ情報のDB登録.
     *
     * @param filePath  ファイルパス
     * @param hierarchy 階層番号(0オリジン)
     * @return DB登録結果（Scan結果）
     */
    @ScanResult
    private int addParentFolderInfo(String filePath, int hierarchy) {
        //親フォルダの一覧を取得する
        //階層が低い順にリストに格納される
        //DB登録時、親フォルダが先に登録されていないと不整合が生じるため
        ArrayList<String> parentFolderList = getParentFolderList(filePath, hierarchy);

        //登録するフォルダのリストを作成
        ArrayList<String> registerFolderPathList = new ArrayList<>();
        for (String path : parentFolderList) {
            if (!mRegisterFolderPathList.contains(path)) {
                registerFolderPathList.add(path);
            }
        }

        //最大数を超過する場合はContentManagerに通知し終了
        if (mAnalyzedFolderCount + registerFolderPathList.size() > MAX_USB_TOTAL_AMOUNT_OF_FOLDERS) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug]"
                + "addParentFolderInfo Max Scan Contents"));
            mContentRegister.updateIsContentNumLimitReached(mUuid, true);
            mAnalyzedFolderCount = MAX_USB_TOTAL_AMOUNT_OF_FOLDERS;
            return ScanResult.MAX_SCAN_CONTENTS;
        }

        //フォルダ情報をDBに登録
        for (String path : registerFolderPathList) {
            mRegisterFolderPathList.add(path);
            ArrayList<FolderFileContent> scannedParentFolders = new ArrayList<>();
            mAnalyzedFolderCount++;

            File item = new File(path);
            String pathWithoutMountPath = item.getPath().replace(mMountPath, "");
            FolderFileContent.Builder builder = new FolderFileContent.Builder();
            FolderFileContent folderFileContent = builder
                .folderFileKind(FolderFileKind.FOLDER)
                .folderFileName(item.getName())
                .modDate(item.lastModified())
                .fileSize(item.length())
                .pathWithoutMountPath(pathWithoutMountPath)
                .parentPath(item.getParent()).build();
            scannedParentFolders.add(folderFileContent);

            boolean isContentNumLimit = isMaxAmountOfFolderFile();
            //フォルダ情報をDB登録
            int addRet = addFolderFileContents(scannedParentFolders, isContentNumLimit);

            if (isContentNumLimit) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug]"
                    + "addParentFolderInfo Max Scan Contents"));
                return ScanResult.MAX_SCAN_CONTENTS;
            }
            if (addRet == RegistResult.FAILED) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug]"
                    + "addParentFolderInfo DB Error"));
                return ScanResult.DB_ERROR;
            } else if (addRet == RegistResult.MAX_MDDB_DATA) {
                // MDDB容量オーバーで削除するMDDBがない場合
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug] "
                    + "addParentFolderInfo Max MDDB Data"));
                return ScanResult.MAX_MDDB_DATA;
            }
        }
        return ScanResult.SUCCEED;
    }

    /**
     * 親フォルダリストの取得.
     *
     * @param filePath  ファイルパス
     * @param hierarchy 階層番号(0オリジン)
     * @return 親フォルダリスト（階層が低いものから順番に格納）
     */
    private ArrayList<String> getParentFolderList(String filePath, int hierarchy) {
        ArrayList<String> parentFolderList = new ArrayList<>();

        File childFile = new File(filePath);
        for (int i = 0; i < hierarchy; i++) {
            //親フォルダを取得
            File parentFile = childFile.getParentFile();
            if (null != parentFile) {
                //取得した情報がフォルダの場合
                if (parentFile.isDirectory()) {
                    //次の解析フォルダを設定
                    childFile = parentFile;
                    //取得した親フォルダを戻り値に追加
                    parentFolderList.add(parentFile.getPath());
                } else {
                    break;
                }
            } else {
                break;
            }
        }

        //リスト順が降順（階層が低いものからの順番となるようにする）
        Collections.reverse(parentFolderList);

        return parentFolderList;
    }


    /**
     * FolderFileScan実行.
     */
    @ScanResult
    int execute() {
        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][IF:IN] "
            + "execute start @WorkerThread").s10(mUuid).s10(mMountPath));

        //DB登録済みフォルダリストをクリア
        mRegisterFolderPathList.clear();
        //スキャン済みファイルのバッファをクリア
        mScannedFilesBuffer.clear();

        // フォルダファイルスキャンの実施
        @ScanResult int ret = scan(0, mMountPath);

        // バッファに残っているファイルをDB登録
        if (!mScannedFilesBuffer.isEmpty()) {
            boolean isContentNumLimit = isMaxAmountOfFolderFile();
            @RegistResult int addRet = addFolderFileContents(mScannedFilesBuffer, isContentNumLimit);
            if (isContentNumLimit) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug]"
                    + "addParentFolderInfo Max Scan Contents"));
                ret = ScanResult.MAX_SCAN_CONTENTS;
            }
            if (addRet == RegistResult.FAILED) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug]"
                    + "addParentFolderInfo DB Error"));
                ret = ScanResult.DB_ERROR;
            } else if (addRet == RegistResult.MAX_MDDB_DATA) {
                // MDDB容量オーバーで削除するMDDBがない場合
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[FolderFileScanner][Debug] "
                    + "addParentFolderInfo Max MDDB Data"));
                ret = ScanResult.MAX_MDDB_DATA;
            }
        }

        //プレイリストファイルをDBに登録
        if (ScanResult.SUCCEED == ret) {
            ret = addPlaylistFileContent();
        }

        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][IF:OUT] execute end @WorkerThread")
            .i1((byte) ret)
            .i2((short) mAnalyzedFolderCount)
            .i2((short) mAnalyzedFileCount)
            .i2((byte) mAnalyzedPlaylists.size()));

        return ret;
    }
}
