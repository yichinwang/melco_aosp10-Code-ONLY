/**
 * @file       PresetTable.java
 * @brief      This class is for creating table in SQLite  database for mixed preset.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Janet Jose Abraham
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.JSON_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.SQLITE_READ_ONLY_DB_EXCEPTION;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteReadOnlyDatabaseException;
import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioUtils;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief This is class creates the mixed preset table in database.
 */
public class PresetTable {

    /**
     * Constant to indicate key for StationIdInfo band to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_BAND = "station_id_band";

    /**
     * Constant to indicate key for NullPointerException :.
     */
    private static final String LOG_CONSTANT_NULL_POINTER = "NullPointerException :";


    /**
     * Constant to keep content provider tag.
     */
    private static final String CONTENT_PROVIDER_TAG = "content://";

    /**
     * Constant to indicate key for stationidinfo object to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_INFO_OBJ = "stationidinfo";

    /**
     * Constant to indicate key for preset list to store in personal account.
     */
    private static final String RADIO_KEY_PRESET_LIST = "preset_list";

    /**
     * Member variable for keeping table name
     */
    private static final String TABLE_NAME = "presetList";

    /**
     * Member variable for keeping icon.
     */
    private static final String COLUMN_ICON = "Icon";

    /**
     * Member variable for keeping database whereClause tag.
     */
    private static final String WHERE_CLAUSE = " = ?";

    /**
     * Member variable for keeping data type Integer.
     */
    private static final String INTEGER = " INTEGER,";

    /**
     * Member variable for keeping data type String.
     */
    private static final String STRING = " STRING,";

    /**
     * Member variable for keeping data type Long.
     */
    private static final String LONG = " LONG,";

    /**
     * Member variable for keeping data type Integer with out coma .
     */
    private static final String INTEGER_END = " INTEGER";

    /**
     * @brief Create the table
     */
    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + RadioConstants.COLUMN_PRESET_INDEX + INTEGER
                    + RadioConstants.RADIO_KEY_BAND + INTEGER
                    + RadioConstants.RADIO_KEY_FREQUENCY + INTEGER
                    + COLUMN_ICON + STRING
                    + RadioConstants.RADIO_KEY_STATION_NAME + STRING
                    + RadioConstants.RADIO_KEY_GENRE_NAME + STRING
                    + RadioConstants.RADIO_KEY_STATION_SHORT_NAME + STRING
                    + RadioConstants.RADIO_KEY_LOGICAL_ID + LONG
                    + RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE + INTEGER
                    + RadioConstants.RADIO_KEY_PHYSICAL_ID + LONG
                    + RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE + INTEGER_END
                    + ")";

    /**
     * Member variable for keeping the instance of Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for PresetTable
     * @param context : Application context.
     */
    public PresetTable(Context context) {
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to create preset table
     * @param db : object of SQLiteDatabase
     */
    public void createTable(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    /**
     * @brief Method to drop preset table
     * @param db : object of SQLiteDatabase
     */
    public void dropTable(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
    }

    /**
     * @brief  Method to insert the values to the preset table
     * @param  presetList : instance of PresetList
     * @return boolean : true if values inserted, otherwise false
     */
    public boolean insert(PresetList presetList) {
        TraceLog.entryLog();
        ContentValues contentValues = new ContentValues();
        contentValues.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.getPresetIndex());
        contentValues.put(RadioConstants.RADIO_KEY_BAND, presetList.getBand());
        contentValues.put(RadioConstants.RADIO_KEY_FREQUENCY, presetList.getFrequency());
        contentValues.put(RadioConstants.RADIO_KEY_STATION_NAME, presetList.getStationName());
        contentValues.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetList.getGenreName());
        contentValues.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetList.getStationShortName());
        contentValues.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetList.getId().getLogicalid());
        contentValues.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList.getId().getLogicalidtype());
        contentValues.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetList.getId().getPhysicalid());
        contentValues.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList.getId().getPhysicalidtype());
        RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
        SQLiteDatabase db = RadioServiceDatabase.getSqLiteDbInstance();
        db.insertWithOnConflict(TABLE_NAME, null, contentValues, SQLiteDatabase.CONFLICT_REPLACE);
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Method to get the number of rows of table/ database
     * @return int : number of rows
     */
    public int getNumberOfRows() {
        TraceLog.entryLog();
        String countQuery = "SELECT  * FROM " + TABLE_NAME;
        RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
        SQLiteDatabase db = RadioServiceDatabase.getSqLiteDbInstance();
        int count = 0;
        Cursor cursor = db.rawQuery(countQuery, null);
        if (cursor != null) {
            count = cursor.getCount();
            cursor.close();
        }
        return count;
    }

    /**
     * @brief Method to update the table row
     * @param presetList : preset list
     * @return int : values to be updated
     */
    public int update(PresetList presetList) {
        TraceLog.entryLog();
        int indexValues = -1;
        ContentValues values = new ContentValues();
        values.put(RadioConstants.COLUMN_PRESET_INDEX, presetList.getPresetIndex());
        values.put(RadioConstants.RADIO_KEY_BAND, presetList.getBand());
        values.put(RadioConstants.RADIO_KEY_FREQUENCY, presetList.getFrequency());
        values.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetList.getGenreName());
        values.put(COLUMN_ICON, presetList.getIcon());
        values.put(RadioConstants.RADIO_KEY_STATION_NAME, presetList.getStationName());
        values.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetList.getStationShortName());
        values.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetList.getId().getLogicalid());
        values.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetList.getId().getLogicalidtype());
        values.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetList.getId().getPhysicalid());
        values.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetList.getId().getPhysicalidtype());
        RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
        SQLiteDatabase db = RadioServiceDatabase.getSqLiteDbInstance();
        // updating row
        try {
            indexValues = db.update(TABLE_NAME, values,
                    RadioConstants.COLUMN_PRESET_INDEX + WHERE_CLAUSE,
                    new String[] {String.valueOf(presetList.getPresetIndex())});
        } catch (SQLiteReadOnlyDatabaseException exception) {
            TraceLog.exceptionLog(SQLITE_READ_ONLY_DB_EXCEPTION, exception);
            mLogUtility.warn(RadioServiceLogIds.RADIO_SQLITE_READ_ONLY_DB_EXCEPTION, exception.toString());
            RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext).closeDb();
            RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
            String presetData = getPresetData();
            try {
                parseJsonData(presetData);
            } catch (JSONException jsonException) {
                TraceLog.exceptionLog(JSON_EXCEPTION, jsonException);
                mLogUtility.warn(RadioServiceLogIds.RADIO_PRESET_PARSE_JSON_EXCEPTION, jsonException.toString());
            }
            db = RadioServiceDatabase.getSqLiteDbInstance();
            indexValues = db.update(TABLE_NAME, values,
                    RadioConstants.COLUMN_PRESET_INDEX + WHERE_CLAUSE,
                    new String[] {String.valueOf(presetList.getPresetIndex())});
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "indexValues : " + indexValues);
        TraceLog.exitLog();
        return indexValues;
    }

    /**
     * @brief Method to get the preset list with id
     * @param number : preset number
     * @return PresetList : list of items
     * @exception NullPointerException : throws null pointer exception in case of null value
     */
    public PresetList getPresetWithId(int number) {
        TraceLog.entryLog();
        PresetList newPresetList = new PresetList();
        int presetCount = RadioUtils.getTotalPresetCount(RadioServiceManager
                .getRadioServiceManagerInstance().getMarketType(), mContext);
        if (number <= presetCount) {
            String countQuery = "SELECT * FROM " + TABLE_NAME + " where "
                    + RadioConstants.COLUMN_PRESET_INDEX + "=" + number;
            RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
            SQLiteDatabase db = RadioServiceDatabase.getSqLiteDbInstance();
            Cursor cursor = db.rawQuery(countQuery, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    newPresetList.setPresetIndex(cursor.getInt(cursor.getColumnIndex(
                            RadioConstants.COLUMN_PRESET_INDEX)));
                    newPresetList.setBand(cursor.getInt(cursor.getColumnIndex(
                            RadioConstants.RADIO_KEY_BAND)));
                    newPresetList.setFrequency(cursor.getInt(cursor.getColumnIndex(
                            RadioConstants.RADIO_KEY_FREQUENCY)));
                    newPresetList.setIcon(cursor.getString(cursor.getColumnIndex(
                            COLUMN_ICON)));
                    newPresetList.setStationName(cursor.getString(cursor.getColumnIndex(
                            RadioConstants.RADIO_KEY_STATION_NAME)));
                    newPresetList.setGenreName(cursor.getString(cursor.getColumnIndex(
                            RadioConstants.RADIO_KEY_GENRE_NAME)));
                    newPresetList.setStationShortName(cursor.getString(cursor.getColumnIndex(
                            RadioConstants.RADIO_KEY_STATION_SHORT_NAME)));
                    StationIdInfo stationIdInfo = new StationIdInfo();
                    long logicalId = cursor.getLong(cursor.getColumnIndex(RadioConstants
                            .RADIO_KEY_LOGICAL_ID));
                    int logicalIdType = cursor.getInt(cursor.getColumnIndex(RadioConstants
                            .RADIO_KEY_LOGICAL_ID_TYPE));
                    long physicalId = cursor.getLong(cursor.getColumnIndex(RadioConstants
                            .RADIO_KEY_PHYSICAL_ID));
                    int physicalIdType = cursor.getInt(cursor.getColumnIndex(RadioConstants
                            .RADIO_KEY_PHYSICAL_ID_TYPE));
                    stationIdInfo.setBand(cursor.getInt(cursor.getColumnIndex(
                            RadioConstants.RADIO_KEY_BAND)));
                    stationIdInfo.setLogicalid(logicalId);
                    stationIdInfo.setLogicalidtype(logicalIdType);
                    stationIdInfo.setPhysicalid(physicalId);
                    stationIdInfo.setPhysicalidtype(physicalIdType);
                    newPresetList.setId(stationIdInfo);

                } while (cursor.moveToNext());
                cursor.close();
            }
        }
        return newPresetList;
    }

    /**
     * @brief Method to get the preset list
     * @return PresetList : list of items
     * @exception NullPointerException : throws null pointer exception in case of null value
     */
    public List<PresetList> getPresetList() {
        TraceLog.entryLog();
        RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
        SQLiteDatabase db = RadioServiceDatabase.getSqLiteDbInstance();
        List<PresetList> results = new ArrayList<>();
        Cursor cursor = db.rawQuery("select * from presetList", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                PresetList item = new PresetList();
                item.setPresetIndex(cursor.getInt(cursor.getColumnIndex(
                        RadioConstants.COLUMN_PRESET_INDEX)));
                item.setStationName(cursor.getString(
                        cursor.getColumnIndex(RadioConstants.RADIO_KEY_STATION_NAME)));
                item.setGenreName(cursor.getString(cursor.getColumnIndex(
                        RadioConstants.RADIO_KEY_GENRE_NAME)));
                item.setStationShortName(cursor.getString(
                        cursor.getColumnIndex(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)));
                item.setFrequency(Integer.parseInt(cursor.getString(
                        cursor.getColumnIndex(RadioConstants.RADIO_KEY_FREQUENCY))));
                item.setIcon(cursor.getString(cursor.getColumnIndex(COLUMN_ICON)));
                item.setBand(Integer.parseInt(cursor.getString(
                        cursor.getColumnIndex(RadioConstants.RADIO_KEY_BAND))));

                long logicalId = cursor.getLong(cursor.getColumnIndex(RadioConstants
                        .RADIO_KEY_LOGICAL_ID));
                int logicalIdType = cursor.getInt(cursor.getColumnIndex(RadioConstants
                        .RADIO_KEY_LOGICAL_ID_TYPE));
                long physicalId = cursor.getLong(cursor.getColumnIndex(RadioConstants
                        .RADIO_KEY_PHYSICAL_ID));
                int physicalIdType = cursor.getInt(cursor.getColumnIndex(RadioConstants
                        .RADIO_KEY_PHYSICAL_ID_TYPE));
                StationIdInfo stationIdInfo = new StationIdInfo();
                stationIdInfo.setBand(cursor.getInt(cursor.getColumnIndex(
                        RadioConstants.RADIO_KEY_BAND)));
                stationIdInfo.setLogicalid(logicalId);
                stationIdInfo.setLogicalidtype(logicalIdType);
                stationIdInfo.setPhysicalid(physicalId);
                stationIdInfo.setPhysicalidtype(physicalIdType);
                item.setId(stationIdInfo);
                results.add(item);
            }
            cursor.close();
        }
        return results;
    }

    /**
     * @brief Method to get preset data from personal account.
     */
    public String getPresetData() {
        TraceLog.entryLog();
        String presetData = null;
        final String presetUrl = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(presetUrl);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null);
            if (cursor == null) {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "cursor is null");
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            presetData = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        } while (cursor.moveToNext());
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                                "else cursor not move first");
                    }
                } finally {
                    cursor.close();
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "contentUri is null");
        }
        TraceLog.exitLog();
        return presetData;
    }

    /**
     * @brief Method to parse Json data from personal account service.
     * @param presetData : preset data to parse.
     * @throws JSONException : Json exception.
     */
    public synchronized void parseJsonData(String presetData) throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.PROF_MNGR_PARSE_DATA, presetData);
        PresetList presetList = new PresetList();
        if (presetData != null) {
            JSONObject jsonObject = new JSONObject(presetData);
            if (jsonObject.has(RADIO_KEY_PRESET_LIST)) {
                JSONArray jArray = jsonObject.getJSONArray(RADIO_KEY_PRESET_LIST);
                for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                        < jArray.length(); presetIndex++) {
                    JSONObject obj = jArray.getJSONObject(presetIndex);
                    presetList.setBand(obj.getInt(RadioConstants.RADIO_KEY_BAND));
                    presetList.setFrequency(obj.getInt(RadioConstants.RADIO_KEY_FREQUENCY));
                    presetList.setPresetIndex(obj.getInt(RadioConstants.COLUMN_PRESET_INDEX));
                    if (obj.has(RadioConstants.RADIO_KEY_STATION_NAME)) {
                        presetList.setStationName(obj.getString(RadioConstants.RADIO_KEY_STATION_NAME));
                    }
                    if (obj.has(RadioConstants.RADIO_KEY_GENRE_NAME)) {
                        presetList.setGenreName(obj.getString(RadioConstants.RADIO_KEY_GENRE_NAME));
                    }
                    if (obj.has(RadioConstants.RADIO_KEY_STATION_SHORT_NAME)) {
                        presetList.setStationShortName(obj.getString(RadioConstants.RADIO_KEY_STATION_SHORT_NAME));
                    }

                    JSONObject stationIdInfo = obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ);
                    StationIdInfo idInfo = new StationIdInfo();
                    if (stationIdInfo.has(RADIO_KEY_STATION_ID_BAND)) {
                        idInfo.setBand(stationIdInfo.getInt(RADIO_KEY_STATION_ID_BAND));
                    }
                    if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID)) {
                        idInfo.setPhysicalid(stationIdInfo.getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID));
                    }
                    if (stationIdInfo.has(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE)) {
                        idInfo.setPhysicalidtype(stationIdInfo.getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE));
                    }
                    if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID)) {
                        idInfo.setLogicalid(stationIdInfo.getInt(RadioConstants.RADIO_KEY_LOGICAL_ID));
                    }
                    if (stationIdInfo.has(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE)) {
                        idInfo.setLogicalidtype(stationIdInfo.getInt(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE));
                    }
                    presetList.setId(idInfo);
                    insert(presetList);
                }
                mLogUtility.info(RadioServiceLogIds.RADIO_PROF_MNGR_JSON_ARRAY, jArray.toString());
            }
        }
        TraceLog.exitLog();
    }
}
