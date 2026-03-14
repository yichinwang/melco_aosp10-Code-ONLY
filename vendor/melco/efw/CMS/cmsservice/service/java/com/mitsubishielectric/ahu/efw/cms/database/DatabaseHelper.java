/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.database;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.DATABASE_HELPER;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.R;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DatabaseHelperEnum;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;

public final class DatabaseHelper extends SQLiteOpenHelper {

    private static final LogdogCMS mLog = new LogdogCMSImpl(DATABASE_HELPER);

    private static final String DATABASE_NAME = "devices.db";

    private static final int DATABASE_VERSION_1 = 1;
    private static final int DATABASE_VERSION_2 = 2;
    private static final int DATABASE_VERSION_3 = 3;

    private Context mContext;

    public DatabaseHelper(@NonNull Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION_3);
        mContext = context;
    }

    @Override
    public void onCreate(@NonNull SQLiteDatabase database) {
        mLog.m(DatabaseHelperEnum.ON_CREATE);

        database.beginTransaction();
        DataBaseStructureInitializer.readDataFromRaw(mContext, database, R.raw.create_version_3);
        database.setTransactionSuccessful();
        database.endTransaction();

        mLog.i(DatabaseHelperEnum.ON_CREATE, "done");
    }

    @Override
    public void onUpgrade(@NonNull SQLiteDatabase database, int oldVersion, int newVersion) {
        mLog.m(DatabaseHelperEnum.ON_UPGRADE, "old:" + oldVersion + ", new:" + newVersion);

        database.beginTransaction();

        if (newVersion > oldVersion) {
            if (oldVersion == DATABASE_VERSION_1) {
                DataBaseStructureInitializer.readDataFromRaw(
                        mContext, database, R.raw.update_to_version_2);
                oldVersion = DATABASE_VERSION_2;
            }
            if (oldVersion == DATABASE_VERSION_2) {
                DataBaseStructureInitializer.readDataFromRaw(
                        mContext, database, R.raw.update_to_version_3);
            }
        }

        database.setTransactionSuccessful();
        database.endTransaction();

        mLog.i(DatabaseHelperEnum.ON_UPGRADE, "done");
    }
}
