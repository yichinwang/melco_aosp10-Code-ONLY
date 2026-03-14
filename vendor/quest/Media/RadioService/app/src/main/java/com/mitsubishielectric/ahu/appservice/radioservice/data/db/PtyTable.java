/**
 * @file       PtyTable.java
 * @brief      This class is for creating table in SQLite  database for pty code.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhijith
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This is class creates the program type(PTY) table in database.
 */
public class PtyTable {

    /**
     * Member variable for keeping table name.
     */
    private static final String TABLE_NAME = "ptyTable";

    /**
     * Constant to keep text for null pointer exception.
     */
    private static final String ILLEGAL_STATE_EXCEPTION = "IllegalStateException";

    /**
     * Member variable for keeping pty code.
     */
    private static final String COLUMN_PTY_CODE = "ptyCode";

    /**
     * Member variable for keeping nafta 8 character pty value.
     */
    private static final String COLUMN_NAFTA_8 = "nafta_8";

    /**
     * Member variable for keeping other region 8 character pty value.
     */
    private static final String COLUMN_OTHERS_8 = "other_8";

    /**
     * Member variable for keeping DAB pty value
     */
    private static final String COLUMN_DAB_8 = "dab_8";

    /**
     * @brief Sql query for creating table.
     */
    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_PTY_CODE + " INTEGER PRIMARY KEY,"
                    + COLUMN_NAFTA_8 + " TEXT,"
                    + COLUMN_OTHERS_8 + " TEXT,"
                    + COLUMN_DAB_8 + " TEXT"
                    + ")";

    /**
     * Memeber variable to store object of Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for PresetTable.
     * @param context : Application context.
     */
    public PtyTable(Context context) {
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to create preset table.
     * @param db : Object of SQLiteDatabase.
     */
    public void createTable(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        storePtyValues(db);
    }

    /**
     * @brief Method to drop preset table.
     * @param db : Object of SQLiteDatabase.
     */
    public void dropTable(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
    }

    /**
     * @brief     Method to get the program type value with pty code.
     * @param     ptyCode : Program type code.
     * @return    PtyInfo : Program type item values.
     * @exception NullPointerException : Throws null pointer exception in case of null value.
     */
    public PtyInfo getPtyInfo(int ptyCode) {
        TraceLog.entryLog();
        PtyInfo newPtyInfo = new PtyInfo();
        String countQuery = "SELECT * FROM " + TABLE_NAME + " where "
                + COLUMN_PTY_CODE + "=" + ptyCode;

        mLogUtility.info(RadioServiceLogIds.RADIO_PTY_INFO_CODE, ptyCode);

        RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
        SQLiteDatabase db = RadioServiceDatabase.getSqLiteDbInstance();
        Cursor cursor = null;
        int code = 0;

        try {
            cursor = db.rawQuery(countQuery, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    if (!cursor.isNull(cursor.getColumnIndex(COLUMN_PTY_CODE))) {
                        code = cursor.getInt(cursor.getColumnIndex(COLUMN_PTY_CODE));
                    }
                    newPtyInfo.setCode(code);
                    int region = RadioCommonInfo.getInstance()
                            .getRegionFromProxiCountryCode();
                    if (RadioCommonInfo.getInstance().getSourceType() == RadioConstants.Band.BAND_DAB) {
                        if (!cursor.isNull(cursor.getColumnIndex(COLUMN_DAB_8))) {
                            newPtyInfo.setGenre(cursor.getString(cursor.getColumnIndex(
                                    COLUMN_DAB_8)));
                        }
                    } else {
                        if (region == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
                            if (!cursor.isNull(cursor.getColumnIndex(COLUMN_NAFTA_8))) {
                                newPtyInfo.setGenre(cursor.getString(cursor.getColumnIndex(
                                        COLUMN_NAFTA_8)));
                            }
                        } else {
                            if (!cursor.isNull(cursor.getColumnIndex(COLUMN_OTHERS_8))) {
                                newPtyInfo.setGenre(cursor.getString(cursor.getColumnIndex(
                                        COLUMN_OTHERS_8)));
                            }
                        }
                    }
                } while (cursor.moveToNext());
            }

        } catch (IllegalStateException e) {
            TraceLog.exceptionLog(ILLEGAL_STATE_EXCEPTION, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return newPtyInfo;
    }

    /**
     * @brief Method to get the program type value with pty code.
     * @param db : Instance of SQLiteDatabase.
     */
    private void storePtyValues(SQLiteDatabase db) {
        String storeValues =
                "INSERT INTO " + TABLE_NAME + "(" + COLUMN_PTY_CODE + " ," + COLUMN_NAFTA_8 + " ," + COLUMN_OTHERS_8
                        + " ," + COLUMN_DAB_8
                        + ") VALUES (0,'None','None','None'),"
                        + "(1,'radio_amfm_textview_pty_code_1_nafta_8','radio_amfm_textview_pty_code_1_others_8',"
                        + "'dab_genre_list_item_news'),"
                        + "(2,'radio_amfm_textview_pty_code_2_nafta_8','radio_amfm_textview_pty_code_2_others_8',"
                        + "'dab_genre_list_item_affairs'),"
                        + "(3,'radio_amfm_textview_pty_code_3_nafta_8','radio_amfm_textview_pty_code_3_others_8',"
                        + "'dab_genre_list_item_info'),"
                        + "(4,'radio_amfm_textview_pty_code_4_nafta_8','radio_amfm_textview_pty_code_4_others_8',"
                        + "'dab_genre_list_item_sport'),"
                        + "(5,'radio_amfm_textview_pty_code_5_nafta_8','radio_amfm_textview_pty_code_5_others_8',"
                        + "'dab_genre_list_item_educate'),"
                        + "(6,'radio_amfm_textview_pty_code_6_nafta_8','radio_amfm_textview_pty_code_6_others_8',"
                        + "'dab_genre_list_item_drama'),"
                        + "(7,'radio_amfm_textview_pty_code_7_nafta_8','radio_amfm_textview_pty_code_7_others_8',"
                        + "'dab_genre_list_item_arts'),"
                        + "(8,'radio_amfm_textview_pty_code_8_nafta_8','radio_amfm_textview_pty_code_8_others_8',"
                        + "'dab_genre_list_item_science'),"
                        + "(9,'radio_amfm_textview_pty_code_9_nafta_8','radio_amfm_textview_pty_code_9_others_8',"
                        + "'dab_genre_list_item_talk'),"
                        + "(10,'radio_amfm_textview_pty_code_10_nafta_8','radio_amfm_textview_pty_code_10_others_8',"
                        + "'dab_genre_list_item_pop'),"
                        + "(11,'radio_amfm_textview_pty_code_11_nafta_8','radio_amfm_textview_pty_code_11_others_8',"
                        + "'dab_genre_list_item_rock'),"
                        + "(12,'radio_amfm_textview_pty_code_12_nafta_8','radio_amfm_textview_pty_code_12_others_8',"
                        + "'dab_genre_list_item_easy'),"
                        + "(13,'radio_amfm_textview_pty_code_13_nafta_8','radio_amfm_textview_pty_code_13_others_8',"
                        + "'dab_genre_list_item_light_classics'),"
                        + "(14,'radio_amfm_textview_pty_code_14_nafta_8','radio_amfm_textview_pty_code_14_others_8',"
                        + "'dab_genre_list_item_classics'),"
                        + "(15,'radio_amfm_textview_pty_code_15_nafta_8','radio_amfm_textview_pty_code_15_others_8',"
                        + "'dab_genre_list_item_other_m'),"
                        + "(16,'radio_amfm_textview_pty_code_16_nafta_8','radio_amfm_textview_pty_code_16_others_8',"
                        + "'dab_genre_list_item_weather'),"
                        + "(17,'radio_amfm_textview_pty_code_17_nafta_8','radio_amfm_textview_pty_code_17_others_8',"
                        + "'dab_genre_list_item_finance'),"
                        + "(18,'radio_amfm_textview_pty_code_18_nafta_8','radio_amfm_textview_pty_code_18_others_8',"
                        + "'dab_genre_list_item_children'),"
                        + "(19,'radio_amfm_textview_pty_code_19_nafta_8','radio_amfm_textview_pty_code_19_others_8',"
                        + "'dab_genre_list_item_factual'),"
                        + "(20,'radio_amfm_textview_pty_code_20_nafta_8','radio_amfm_textview_pty_code_20_others_8',"
                        + "'dab_genre_list_item_religion'),"
                        + "(21,'radio_amfm_textview_pty_code_21_nafta_8','radio_amfm_textview_pty_code_21_others_8',"
                        + "'dab_genre_list_item_phone_in'),"
                        + "(22,'radio_amfm_textview_pty_code_22_nafta_8','radio_amfm_textview_pty_code_22_others_8',"
                        + "'dab_genre_list_item_travel'),"
                        + "(23,'radio_amfm_textview_pty_code_23_nafta_8','radio_amfm_textview_pty_code_23_others_8',"
                        + "'dab_genre_list_item_leisure'),"
                        + "(24,'radio_amfm_textview_pty_code_24_nafta_8','radio_amfm_textview_pty_code_24_others_8',"
                        + "'dab_genre_list_item_jazz'),"
                        + "(25,'radio_amfm_textview_pty_code_25_nafta_8','radio_amfm_textview_pty_code_25_others_8',"
                        + "'dab_genre_list_item_country'),"
                        + "(26,'radio_amfm_textview_pty_code_26_nafta_8','radio_amfm_textview_pty_code_26_others_8',"
                        + "'dab_genre_list_item_nation_m'),"
                        + "(27,'','radio_amfm_textview_pty_code_27_others_8','dab_genre_list_item_oldies'),"
                        + "(28,'','radio_amfm_textview_pty_code_28_others_8','dab_genre_list_item_folk'),"
                        + "(29,'radio_amfm_textview_pty_code_29_nafta_8','radio_amfm_textview_pty_code_29_others_8',"
                        + "'dab_genre_list_item_document'),"
                        + "(30,'radio_amfm_textview_pty_code_30_nafta_8'"
                        + ",'radio_amfm_textview_pty_code_30_others_8',''),"
                        + "(31,'radio_amfm_textview_pty_code_31_nafta_8',"
                        + "'radio_amfm_textview_pty_code_31_others_8','')";
        db.execSQL(storeValues);
    }

}
