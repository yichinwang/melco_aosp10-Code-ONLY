/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_MAIN;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RestrictTo;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiver;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScanner;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScannerImpl;

import java.nio.charset.Charset;
import java.util.Locale;

/**
 * Common interface of MDDB module.
 *
 * <p class="japanese">MDDBモジュール共通インターフェース
 */
public class MddbModule {

    private static @Nullable HandlerThread sMddbMainThread;
    private static @Nullable Handler sMddbMainThreadHandler;

    private static ContentManagerImpl sContentManager = new ContentManagerImpl();
    private static StorageDeviceReceiverImpl sStorageReceiver = new StorageDeviceReceiverImpl();
    private static StorageScannerImpl sStorageScanner = new StorageScannerImpl(sContentManager, sStorageReceiver);
    private static boolean sIsStart = false; // start実行フラグ
    private static boolean sIsLoggerInitialized = false;

    /**
     * Return ContentManager.
     *
     * <p class="japanese">ContentManagerを返却する。
     *
     * @return ContentManager
     */
    @NonNull
    public static ContentManager getContentManager() {
        return sContentManager;
    }

    /**
     * Set ContentManager.
     * This method is only used by testing.
     *
     * @param contentManager ContentManager
     */
    @RestrictTo(RestrictTo.Scope.TESTS)
    public static void setContentManager(@NonNull ContentManagerImpl contentManager) {
        sContentManager = contentManager;
    }

    /**
     * Return StorageScanner.
     *
     * <p class="japanese">StorageScannerを返却する。
     *
     * @return StorageScanner
     */
    @NonNull
    public static StorageScanner getStorageScanner() {
        return sStorageScanner;
    }

    /**
     * Set StorageScanner.
     * This method is only used by testing.
     *
     * @param storageScanner StorageScanner
     */
    @RestrictTo(RestrictTo.Scope.TESTS)
    public static void setStorageScanner(@NonNull StorageScannerImpl storageScanner) {
        sStorageScanner = storageScanner;
    }

    /**
     * Return StorageDeviceReceiver.
     *
     * <p class="japanese">StorageDeviceReceiverを返却する。
     *
     * @return StorageDeviceReceiver
     */
    @NonNull
    public static StorageDeviceReceiver getStorageReceiver() {
        return sStorageReceiver;
    }

    /**
     * Set StorageDeviceReceiver.
     * This method is only used by testing.
     *
     * @param storageDeviceReceiver StorageDeviceReceiver
     */
    @RestrictTo(RestrictTo.Scope.TESTS)
    public static void setStorageReceiver(@NonNull StorageDeviceReceiverImpl storageDeviceReceiver) {
        sStorageReceiver = storageDeviceReceiver;
    }

    /**
     * Start MDDB related module(ContentManager, StorageScanner, StorageDeviceReceiver).
     *
     * <p class="japanese">MDDB関連モジュール(ContentManager, StorageScanner, StorageDeviceReceiver)を開始する。
     *
     * <p>Expect to be called only once at startup.
     *
     * <p class="japanese">起動時に一度だけ呼ばれることを期待する。
     *
     * <p>Before calling this API, granting {@code READ_EXTERNAL_STORAGE}.
     *
     * <p class="japanese">このAPIを呼び出す前に、{@code READ_EXTERNAL_STORAGE}を付与すること。
     *
     * @param context context. Not {@code null}.
     *                <span class="japanese">(コンテキスト。非{@code null}。)</span>
     * @param locale  which uses for music content sort. Not {@code null}.
     *                <span class="japanese">(音楽コンテンツのソートに利用するロケール。非{@code null}。)</span>
     * @param charset default string code which uses for analysis Playlist file. Not {@code null}.
     *                <span class="japanese">(Playlistファイルの解析に利用するデフォルトの文字コード。非{@code null}。)</span>
     * @throws NullPointerException When {@code context} is {@code null}.
     *                              <span class="japanese">({@code context}が{@code null}の場合)</span>
     * @throws NullPointerException When {@code localCode} is {@code null}.
     *                              <span class="japanese">({@code localCode}が{@code null}の場合)</span>
     * @throws NullPointerException When {@code READ_EXTERNAL_STORAGE} is not granted.
     *                              <span class="japanese">({@code READ_EXTERNAL_STORAGE}が付与されていない場合)</span>
     */
    public static void start(@NonNull Context context, @NonNull Locale locale, @NonNull Charset charset) {
        if (!sIsLoggerInitialized) {
            MLogger.initialize();
            sIsLoggerInitialized = true;
        }
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule][IF:IN] start").s10(locale.getLanguage()).s10(charset.name()));

        if (sIsStart) {
            MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule] start :MddbModule has already started."));
            return;
        }
        sIsStart = true;

        if (null == sMddbMainThread) {
            MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule] start :Create sMddbMainThread."));
            sMddbMainThread = new HandlerThread("MddbMainThreadHandler");
            sMddbMainThread.start();
        }
        if (null == sMddbMainThreadHandler) {
            MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule] start :Create sMddbMainThreadHandler."));
            sMddbMainThreadHandler = new Handler(sMddbMainThread.getLooper());
            sStorageScanner.setMainThreadHandler(sMddbMainThreadHandler);
            sStorageReceiver.setMainThreadHandler(sMddbMainThreadHandler);
        }

        // 仕向地情報を取得する。
        Destination.setUp();

        // StorageScannerをStorageReceiverより前にStartすることにより、
        // Intent受信前にsubscribeすることを保証し排他不要としている。
        sContentManager.start(context, locale);
        sStorageScanner.start(context, charset);
        sStorageReceiver.start(context);
    }

    /**
     * Stop MDDB related module(ContentManager, StorageScanner, StorageDeviceReceiver).
     *
     * <p class="japanese">MDDB関連モジュール(ContentManager, StorageScanner, StorageDeviceReceiver)を停止する。
     *
     * <p>Expect to be called only once at shutdown.
     *
     * <p class="japanese">シャットダウン時に一度だけ呼ばれることを期待する。
     */
    public static void stop() {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule][IF:IN] stop"));

        if (!sIsStart) {
            MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule] stop : MddbModule has not started."));
            return;
        }
        sIsStart = false;

        sContentManager.stop();
        sStorageScanner.stop();
        sStorageReceiver.stop();
    }

    /**
     * Stop scanning and delete all data of MDDB.
     *
     * <p class="japanese">スキャンを停止し、MDDB内の全データを削除する。
     *
     * <p>After above processing completed, carry out Scan from beginning.
     *
     * <p class="japanese">上記処理の完了後、スキャンを最初から実施する。
     */
    public static void systemReset() {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule][IF:IN] systemReset"));

        sStorageScanner.systemReset();

        MLogger.info(log(LOG_KIND_PDB_MAIN, "[MddbModule][IF:OUT] systemReset"));
    }
}
