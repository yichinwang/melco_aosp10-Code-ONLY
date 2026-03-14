/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;

import java.util.Locale;

public class ContentManagerTestUtil {
    private static final Context mContext = InstrumentationRegistry.getTargetContext();
    private static final String VOLUME_DATABASE_NAME = "volumes.db";

    private static MediaContentDatabase mDataBase;
    private static boolean isCreated = false;
    
    public static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return new StorageVolumeInfo.Id(uuid);
    }

    public static StorageVolumeInfo newStorageVolumeInfo(String uuid, @MediaKind int mediaKind, @NonNull String volumeName, @NonNull String mountPath) {
        return new StorageVolumeInfo(new StorageVolumeInfo.Id(uuid), mediaKind, volumeName, mountPath, "", "");
    }

    public static ContentInfo newContentInfo(@ContentKind int contentKind, boolean isExistScannedContent, boolean isExistUnScannedContent) {
        ContentInfo info = new ContentInfo(contentKind);
        info.setIsExistScannedContent(isExistScannedContent);
        info.setIsExistUnScannedContent(isExistUnScannedContent);
        return info;
    }

    public static ScanInfo newScanInfo(@ScanStatus int scanStatus, boolean isMddbSizeLimitReached, boolean isContentNumLimitReached, boolean isMddbError) {
        return new ScanInfo(scanStatus, isMddbSizeLimitReached, isContentNumLimitReached, isMddbError);
    }

    public static CategoryKeywordSearchToken newCategoryKeywordSearchToken(
            @NonNull StorageVolumeInfo.Id storageVolumeInfoId,
            @NonNull CategoryListItem.Id categoryListItemId,
            @CategoryKind int categoryKind
    ) {
        return new CategoryKeywordSearchToken(storageVolumeInfoId, categoryListItemId, categoryKind);
    }

    public static FolderFileKeywordSearchToken newFolderFileKeywordSearchToken(
            @NonNull StorageVolumeInfo.Id storageVolumeInfoId,
            @NonNull FolderFileListItem.Id folderFileListItemId,
            @FolderFileKeywordSearchType int type
    ) {
        return new FolderFileKeywordSearchToken(storageVolumeInfoId, folderFileListItemId, type);
    }

    @NonNull
    static public void setDatabaseFactory(ContentManagerImpl contentManager, final Context context, final Locale locale) {
        contentManager.setDatabaseFactory(new StorageVolumeDatabase.Factory() {
            @Override
            public StorageVolumeDatabase createDatabase(String name) {
                StorageVolumeDatabase database  = new StorageVolumeDatabase(context, locale,  null);
                return database;
            }
        });
    }

    @NonNull
    static public void setMediaContentDatabaseFactory(ContentManagerImpl contentManager, final Context context, final Locale locale) {
        contentManager.setMediaContentDatabaseFactory(new MediaContentDatabase.Factory() {
            @Override
            public MediaContentDatabase createDatabase(String name) {
                MediaContentDatabase dataBase  = new MediaContentDatabase(context, locale, null);
                return dataBase;
            }

            @Override
            public void closeDataBase(MediaContentDatabase db) {
                db.close();
            }
        });
    }


    @NonNull
    //差分スキャンテスト用
    static public void setMediaContentDatabaseFactoryNonClose(ContentManagerImpl contentManager, final Context context, final Locale locale) {
        contentManager.setMediaContentDatabaseFactory(new MediaContentDatabase.Factory() {
            @Override
            public MediaContentDatabase createDatabase(String name) {
                if(false == isCreated) {
                    Locale locale = new Locale("en", "US");
                    mDataBase  = new MediaContentDatabase(context, locale, null);
                    isCreated = true;
                }
                return mDataBase;
            }

            @Override
            public void closeDataBase(MediaContentDatabase db) {
                //db.close();
            }
        });
    }



    static public void closeDataBase() {
        if (null!=mDataBase) {
            mDataBase.close();
        }
        isCreated = false;
    }




}
