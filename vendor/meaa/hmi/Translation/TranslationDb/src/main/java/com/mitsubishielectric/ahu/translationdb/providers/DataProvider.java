package com.mitsubishielectric.ahu.translationdb.providers;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo;
import com.mitsubishielectric.ahu.translationdb.DataBaseHelper;
import com.mitsubishielectric.ahu.translationdb.DatabaseInitializer;

import static com.mitsubishielectric.ahu.translationapi.providers.Constants.AUTHORITY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.ISO_CODE_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.PRODUCT_VARIANT_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.QUERY_LIMIT;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.STATE_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.STRING_INFO_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TEXT_VIEW_INFO_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TEXT_VIEW_INFO_RAW_INSERT_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TRANSLATION_FOR_LOCALE_PATH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TRANSLATION_PATH;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class DataProvider extends ContentProvider {
    private final String LOG_TAG = getClass().getSimpleName();

    private static final int CODE_TEXT_INFO = 14001;
    private static final int CODE_STATE = 14002;
    private static final int CODE_PRODUCT_VARIANT = 14003;
    private static final int CODE_ISO_CODE = 14004;
    private static final int CODE_STRING_INFO = 14005;
    private static final int CODE_TRANSLATION = 14006;
    private static final int CODE_TRANSLATION_FOR_LOCALE = 14007;
    private static final int CODE_SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID = 14008;
    private static final int CODE_TEXT_VIEW_INFO_RAW_SQL = 14009;
    private static final int CODE_SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE = 14010;
    private static final String UNSUPPORTED_SURROGATE_CHARACTER = "[\ud800\udc00-\udbff\udfff\ud800-\udfff]";

    private DataBaseHelper mDataBaseHelper;
    private SQLiteDatabase mDataBase;

    private static final UriMatcher mUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        mUriMatcher.addURI(AUTHORITY, STATE_PATH, CODE_STATE);
        mUriMatcher.addURI(AUTHORITY, ISO_CODE_PATH, CODE_ISO_CODE);
        mUriMatcher.addURI(AUTHORITY, STRING_INFO_PATH, CODE_STRING_INFO);
        mUriMatcher.addURI(AUTHORITY, TRANSLATION_PATH, CODE_TRANSLATION);
        mUriMatcher.addURI(AUTHORITY, TEXT_VIEW_INFO_PATH, CODE_TEXT_INFO);
        mUriMatcher.addURI(AUTHORITY, PRODUCT_VARIANT_PATH, CODE_PRODUCT_VARIANT);
        mUriMatcher.addURI(AUTHORITY, TRANSLATION_FOR_LOCALE_PATH, CODE_TRANSLATION_FOR_LOCALE);
        mUriMatcher.addURI(AUTHORITY, TEXT_VIEW_INFO_RAW_INSERT_PATH, CODE_TEXT_VIEW_INFO_RAW_SQL);
        mUriMatcher.addURI(AUTHORITY, SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_PATH, CODE_SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID);
        mUriMatcher.addURI(AUTHORITY, SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_PATH, CODE_SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE);
    }

    @Override
    public boolean onCreate() {
        GLog.initLogdog(Logger.MEAA_TRUNCATION_FUNCTION_ID);
        DatabaseInitializer.setupDb(getContext());
        mDataBaseHelper = new DataBaseHelper(getContext());

        /**
         * Create a write able database which will trigger its
         * creation if it doesn't already exist.
         */
        mDataBase = mDataBaseHelper.getWritableDatabase();

        GLog.i(LOG_TAG, "onCreate finished; DB = " + mDataBase);
        return mDataBase != null;
    }

    @Nullable
    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        GLog.i(LOG_TAG, "query: Uri = " + uri.getPath());
        SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
        Cursor cursor;
        String limit = uri.getQueryParameter(QUERY_LIMIT);

        switch (mUriMatcher.match(uri)) {
            case CODE_TEXT_INFO:
                queryBuilder.setTables("text_view_info");
                break;
            case CODE_ISO_CODE:
                queryBuilder.setTables("iso_code");
                break;
            case CODE_PRODUCT_VARIANT:
                queryBuilder.setTables("product_variant");
                break;
            case CODE_STATE:
                queryBuilder.setTables("state");
                break;
            case CODE_STRING_INFO:
                queryBuilder.setTables("string_info");
                break;
            case CODE_TRANSLATION:
                queryBuilder.setTables("translation");
                break;
            case CODE_TRANSLATION_FOR_LOCALE:
                queryBuilder.setTables("translation, iso_code, string_info");
                break;
            case CODE_SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID:
                return mDataBase.rawQuery(createStringIdBasedQuery(), selectionArgs);
            case CODE_SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE:
                return mDataBase.rawQuery(createStringValueBasedQuery(), selectionArgs);
            default:
                GLog.w(LOG_TAG, "Query unknown URI " + uri);
                return null;
        }
        cursor = queryBuilder.query(mDataBase, projection, selection, selectionArgs, null, null, sortOrder, limit);
        return cursor;
    }

    @Nullable
    @Override
    public String getType(Uri uri) {
        switch (mUriMatcher.match(uri)) {
            case CODE_TEXT_INFO:
            case CODE_ISO_CODE:
            case CODE_PRODUCT_VARIANT:
            case CODE_STATE:
                return "";

            default:
                GLog.w(LOG_TAG, "GetType unsupported URI:" + uri);
                return null;
        }
    }

    @Nullable
    @Override
    public Uri insert(Uri uri, ContentValues values) {
        GLog.i(LOG_TAG, "insert: Uri = " + uri.getPath());
        String tables;
        switch (mUriMatcher.match(uri)) {
            case CODE_TEXT_INFO:
                tables = "text_view_info";
                break;
            case CODE_TEXT_VIEW_INFO_RAW_SQL:
                String sql = getTextViewInfoRawInsertSql(values);
                mDataBase.execSQL(sql);
                return uri;
            case CODE_ISO_CODE:
                tables = "iso_code";
                break;
            case CODE_PRODUCT_VARIANT:
                tables = "product_variant";
                break;
            case CODE_STATE:
                tables = "state";
                break;
            case CODE_STRING_INFO:
                tables = "string_info";
                break;
            case CODE_TRANSLATION:
                tables = "translation";
                break;
            default:
                GLog.w(LOG_TAG, "Insert unknown URI " + uri);
                return null;
        }
        getContext().getContentResolver().notifyChange(uri, null);
        long result = mDataBase.insert(tables, null, values);
        return Uri.withAppendedPath(uri, String.valueOf(result));
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        GLog.i(LOG_TAG, "delete: Uri = " + uri.getPath());
        String tableName;
        int result;
        switch (mUriMatcher.match(uri)) {
            case CODE_TEXT_INFO:
                tableName = "text_view_info";
                break;
            case CODE_ISO_CODE:
                tableName = "iso_code";
                break;
            case CODE_PRODUCT_VARIANT:
                tableName = "product_variant";
                break;
            case CODE_STATE:
                tableName = "state";
                break;
            case CODE_STRING_INFO:
                tableName = "string_info";
                break;
            case CODE_TRANSLATION:
                tableName = "translation";
                break;
            default:
                GLog.w(LOG_TAG, "Delete unknown URI " + uri);
                return 0;
        }
        result = mDataBase.delete(tableName, selection, selectionArgs);
        getContext().getContentResolver().notifyChange(uri, null);
        return result;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        GLog.i(LOG_TAG, "update: Uri = " + uri.getPath());
        int result;
        String tableName;
        switch (mUriMatcher.match(uri)) {
            case CODE_TEXT_INFO:
                tableName = "text_view_info";
                break;
            case CODE_ISO_CODE:
                tableName = "iso_code";
                break;
            case CODE_PRODUCT_VARIANT:
                tableName = "product_variant";
                break;
            case CODE_STATE:
                tableName = "state";
                break;
            case CODE_STRING_INFO:
                tableName = "string_info";
                break;
            case CODE_TRANSLATION:
                tableName = "translation";
                break;

            default:
                GLog.w(LOG_TAG, "Update unknown URI " + uri);
                return 0;
        }
        result = mDataBase.update(tableName, values, selection, selectionArgs);
        getContext().getContentResolver().notifyChange(uri, null);
        return result;
    }

    @Override
    public int bulkInsert(@NonNull Uri uri, @NonNull ContentValues[] values) {
        int result = 0;
        String tableName;
        try {
            switch (mUriMatcher.match(uri)) {
                case CODE_TRANSLATION:
                    tableName = "translation";
                    result = performBulkInsert(tableName, values);
                    break;
                default:
                    GLog.w(LOG_TAG, "Unknown URI " + uri);
            }
        } catch (Exception e) {
            GLog.w(LOG_TAG, "Something went wrong during bulkInsert(...) ");
        }

        return result;
    }

    private int performBulkInsert(String tableName, ContentValues[] values) {
        int result = 0;
        long rowId;
        try {
            mDataBase.beginTransaction();
            for (ContentValues cv : values) {
                rowId = mDataBase.insert(tableName, null, cv);
                if (rowId > 0) result++;
            }
            mDataBase.setTransactionSuccessful();
        } catch (Exception e) {
            GLog.w(LOG_TAG, "performBulkInsert(...) FAILED");
        } finally {
            mDataBase.endTransaction();
        }

        return result;
    }

    @NonNull
    private String getTextViewInfoRawInsertSql(ContentValues values) {
        StringBuilder sb = new StringBuilder();
        sb.append("INSERT INTO text_view_info (");
        sb.append(TextViewInfo.Keys.TEXT_FIELD_ID);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.STRING_ID);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.ACTUAL_TEXT);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.WIDTH);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.HEIGHT);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.FONT_SIZE);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.LINE_COUNT);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.FONT_FACE);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.FONT_STYLE);
        sb.append(", ");
        sb.append(TextViewInfo.Keys.ISO_CODE_ID);
        sb.append(") VALUES ('");
        sb.append(values.get(TextViewInfo.Keys.TEXT_FIELD_ID));
        sb.append("', ");
        sb.append("(select id from string_info where name LIKE '");
        sb.append(values.get("string_info.name"));
        sb.append("'), '");
        String actualText = (String)values.get(TextViewInfo.Keys.ACTUAL_TEXT);
        sb.append(actualText.replaceAll(UNSUPPORTED_SURROGATE_CHARACTER, " "));
        sb.append("', ");
        sb.append(values.get(TextViewInfo.Keys.WIDTH));
        sb.append(", ");
        sb.append(values.get(TextViewInfo.Keys.HEIGHT));
        sb.append(", ");
        sb.append(values.get(TextViewInfo.Keys.FONT_SIZE));
        sb.append(", ");
        sb.append(values.get(TextViewInfo.Keys.LINE_COUNT));
        sb.append(", '");
        sb.append(values.get(TextViewInfo.Keys.FONT_FACE));
        sb.append("', '");
        sb.append(values.get(TextViewInfo.Keys.FONT_STYLE));
        sb.append("', (select id from iso_code where name LIKE '");
        sb.append(values.get("iso_code.name"));
        sb.append("'));");
        return sb.toString();
    }

    /**
     * Creates a query string for selecting a minimum width text field
     * among a set of text fields that display a string with the same id.
     * @return raw sql query string
     */
    private String createStringIdBasedQuery() {
        return "SELECT * FROM text_view_info WHERE string_id=? AND width = (SELECT MIN(width) FROM text_view_info WHERE string_id=?) limit 1;";
    }

    /**
     * Creates a query string for selecting a minimum width text field
     * among a set of text fields that display a string with the same text value.
     * @return raw sql query string
     */
    private String createStringValueBasedQuery() {
        return "SELECT * FROM text_view_info WHERE actual_text LIKE ? AND width = (SELECT MIN(width) FROM text_view_info WHERE actual_text LIKE ?) limit 1;";
    }
}
