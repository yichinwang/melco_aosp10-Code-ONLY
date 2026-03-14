/**
 * @file        ContactsDbHelper.java
 * @brief       This class is used to handle all DB operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.CONST_EQUALS;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.CONST_SINGLE_QOUTE;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.MARKET_TYPE_APAC;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.EmergencyConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.Phone;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.Photo;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.SearchType;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.StructuredName;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.DataColumn;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class is used handle DB operations
 */
public class ContactsDbHelper extends SQLiteOpenHelper {

    /**
     * Constant to represent Phonebook Db name
     */
    private static final String DB_NAME = "phonebook_db";

    /**
     * Constant to represent the DB version
     */
    private static final int DB_VERSION = 6;

    /**
     *
     */
    private static final String QUERY_CREATE_TABLE_IF_NOT_EXISTS
            = "CREATE TABLE IF NOT EXISTS %s ( %s INTEGER PRIMARY KEY AUTOINCREMENT , ";

    /**
     * String constant query for fetching contact image.
     */
    private static final String CONTACT_IMAGE_FETCH_QUERY = "%s = '%s' AND %s IS NOT NULL";

    /**
     * Query structure to create Accounts table
     */
    private static final String QUERY_CREATE_ACCOUNTS_TABLE
                = QUERY_CREATE_TABLE_IF_NOT_EXISTS  + "%s VARCHAR , %s VARCHAR )";

    /**
     * Query structure to create RawContacts table for APAC Market
     */
    private static final String QUERY_CREATE_RAW_CONTACTS_TABLE_FOR_VARIANT
            = QUERY_CREATE_TABLE_IF_NOT_EXISTS
            + "%s VARCHAR , %s INTEGER , %s INTEGER, %s VARCHAR, %s VARCHAR, %s VARCHAR, %s VARCHAR, "
            + "%s VARCHAR, %s VARCHAR, %s VARCHAR, %s VARCHAR ) ";

    /**
     * Query structure to create Data table for APAC market
     */
    private static final String QUERY_CREATE_DATA_TABLE_FOR_VARIANT
            = QUERY_CREATE_TABLE_IF_NOT_EXISTS
            + "%s VARCHAR , %s INTEGER , %s VARCHAR , %s VARCHAR , %s VARCHAR , %s VARCHAR , "
            + "%s VARCHAR, %s VARCHAR, %s VARCHAR , %s INTEGER , %s INTEGER , %s INTEGER , "
            + "%s VARCHAR, %s INTEGER , %s VARCHAR,  %s INTEGER ,%s VARCHAR, %s VARCHAR, %s INTEGER, "
            + "%s VARCHAR, %s VARCHAR, FOREIGN KEY ( %s ) "
            +  "REFERENCES %s ( %s ) ON DELETE CASCADE )";


    /**
     * Query structure to drop table
     */
    private static final String QUERY_DROP_TABLE = "DROP TABLE IF EXISTS %s";

    /**
     * Query structure to select Contact id list from RawContacts table
     */
    private static final String QUERY_SELECT_CONTACTS_IDS = "select %s from %s where %s = '%s'";

    /**
     * Query structure to select Contact id list from hashcode
     */
    private static final String QUERY_SELECT_CONTACT_ID_FOR_HASHCODE = "select %s from %s where %s = %s";

    /**
     * Query structure to select id list for contacts with image
     */
    private static final String QUERY_SELECT_ID_CONTACT_WITH_IMAGE =
            "SELECT DISTINCT( %s ) FROM %s where %s IS NOT NULL";
    /**
     * Query structure to select hashcode list for contacts with image
     */
    private static final String QUERY_SELECT_HASHCODE_CONTACT_WITH_IMAGE =
            "SELECT DISTINCT( %s ) FROM %s where %s = '%s' AND %s IN ( %s )";

    /**
     * Query structure to select Favorite Contact id list from Data table
     */
    private static final String QUERY_SELECT_FAVORITE_CONTACTS_IDS = "select %s from %s INNER JOIN %s "
            + " on %s=%s where %s = '%s' AND  %s = %s";

    /**
     * Query structure to select Contact id list from RawContacts table for list of hashcode
     */
    private static final String QUERY_SELECT_CONTACTS_IDS_FOR_HASHCODE = "select %s from %s where "
            + "%s IN ( %s ) AND  %s = '%s'";

    /**
     * Query structure to select contacts data info from Data table
     */
    private static final String QUERY_SELECT_CONTACTS_DATA
            = "select %s from %s where %s IN ( %s ) ORDER BY %s ASC, "
            + "%s COLLATE LOCALIZED ASC";

    /**
     * Query structure to select contacts data info from Data table
     */
    private static final String QUERY_SELECT_CONTACTS_DATA_IN_APAC_MARKET
            = "select %s from %s where %s IN ( %s ) ORDER BY %s ASC ";

    /**
     * Query structure to select account Id
     */
    private static final String QUERY_SELECT_ACCOUNT_ID = "select %s from %s where %s = '%s'";

    /**
     * Query structure to select favorite contact based on hashcode
     */
    private static final String QUERY_UPDATE_FAVORITE_CONTACT_VALUE
            = "UPDATE %s SET %s = '%s',%s = %s  where %s = '%s' AND %s = '%s' AND %s = '%s'";

    /**
     * Query structure to select favorite contact based on hashcode
     */
    private static final String QUERY_UPDATE_SHORTCUT_CONTACT_VALUE
            = "UPDATE %s SET %s = '%s', %s = '%s' where %s = '%s'";

    /**
     * Query structure to select shortcut contact based on hashcode
     */
    private static final String QUERY_SELECT_SHORTCUT_CONTACT_FOR_HASHCODE
            = "select %s from  %s inner join %s on %s=%s where  %s = '%s'";

    /**
     * Query structure to select favorite contacts
     */
    private static final String QUERY_SELECT_FAVORITE_CONTACTS
            = "select %s from  %s inner join %s on %s=%s where  %s = '%s' and %s = '%s' "
            + "order by CAST(%s AS INTEGER) ";


    /**
     * Query structure to select favorite contacts
     */
    private static final String QUERY_SELECT_SHORTCUT_CONTACTS
            = "select %s from  %s inner join %s on %s=%s where  %s = '%s' and %s = '%s' order by %s";

    /**
     * Query selection clause to delete contacts
     */
    private static final String SELECTION_CLAUSE_TO_DELETE_CONTACTS
            = "%s IN ( %s ) AND %s = '%s'";

    /**
     * Query to insert favorite value to contacts table.
     */
    private static final String QUERY_UPDATE_FAVORITE_VALUE =
            "UPDATE %s SET %s = '%s', %s = '%s' where %s = '%s' AND %s = '%s' AND %s = '%s'";

    /**
     * Query to update list position on deletion.
     */
    private static final String QUERY_UPDATE_FAVORITE_LIST_POSITION_ON_DELETION =
            "UPDATE %s SET %s = %s - 1 where  %s > %s";

    /**
     * Query to update favorite position to upwards on dragging item downwards .
     */
    private static final String QUERY_UPDATE_FAVORITE_POSITION_UPWARDS =
            "UPDATE %s SET %s =  %s - 1 WHERE %s > %s AND %s <= %s AND %s in ( %s )";

    /**
     * Query to update favorite position to downwards on dragging item upwards .
     */
    private static final String QUERY_UPDATE_FAVORITE_POSITION_DOWNWARDS =
            "UPDATE %s SET %s =  %s + 1 WHERE %s >= %s AND %s < %s AND %s in ( %s )";

    /**
     * Query to update favorite position to particular position.
     */
    private static final String QUERY_UPDATE_FAVORITE_POSITION_TO_POSITION =
            "UPDATE %s SET %s = '%s' where %s = '%s' AND %s = '%s' AND %s = '%s'";
    /**
     * Query to select contacts by name.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_NAME =
            "select %s from %s inner join %s on %s = %s where %s LIKE ? AND %s = ? "
                    + "AND %s = '%s' ORDER BY %s COLLATE NOCASE ASC, %s COLLATE LOCALIZED ASC";

    /**
     * Query to select contacts by name condition
     */
    private static final String QUERY_SELECT_CONTACTS_BY_NAME_CONDITION =
            "SELECT %s FROM %s INNER JOIN %s ON %s = %s WHERE ";

    /**
     * Query to select contacts by name for APAC Market - Japan.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_NAME_JAPAN =
            QUERY_SELECT_CONTACTS_BY_NAME_CONDITION
            + "(COALESCE(%s,'') || ' ' || COALESCE(%s,'')  LIKE ? OR COALESCE(%s||%s,'') "
            + "LIKE ? OR COALESCE(%s,'') || ' ' || COALESCE(%s,'')  LIKE ? OR COALESCE(%s||%s,'') "
            + "LIKE ?) AND %s = ? ORDER BY %s COLLATE NOCASE ASC";
    /**
     * Query to select contacts by name for APAC Market - China.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_NAME_CHINA =
            QUERY_SELECT_CONTACTS_BY_NAME_CONDITION
                    + "(COALESCE(%s,'') || ' ' || COALESCE(%s,'')  LIKE ? OR  COALESCE(%s||%s,'') "
                    + "LIKE ? OR  COALESCE(%s,'') LIKE ? OR COALESCE(%s,'') || ' ' || COALESCE(%s,'') "
                    + "LIKE ? OR COALESCE(%s||%s,'') "
                    + "LIKE ? OR COALESCE(%s,'') || ' ' || COALESCE(%s,'')  LIKE ? OR  COALESCE(%s||%s,'') "
                    + "LIKE ? OR COALESCE(%s,'')"
                    + "LIKE ? OR COALESCE(%s,'') || ' ' || COALESCE(%s,'')  LIKE ? OR COALESCE(%s||%s,'') "
                    + "LIKE ? OR SUBSTR(%s,1,1) ||''|| SUBSTR(%s,1,1) LIKE ?) AND %s = ?"
                    + " ORDER BY %s COLLATE NOCASE ASC";
    /**
     * Query to select contacts by name for APAC Market - Korea.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_NAME_KOREA =
            QUERY_SELECT_CONTACTS_BY_NAME_CONDITION
                    + " ACCOUNT_NAME = ? AND (%s)"
                    + " ORDER BY %s COLLATE NOCASE ASC";

    /**
     * Query to select contacts by contact Id.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_CONTACT_ID =
            "SELECT %s FROM %s INNER JOIN %s ON %s = %s WHERE %s = ? AND %s = ?";

    /**
     * Query to select contacts by raw contact Id.
     */
    private static final String QUERY_SELECT_FAVORITR_POSITION_BY_ID =
            "SELECT %s FROM %s WHERE %s = '%s' AND %s = '%s' AND %s = '%s' AND %s = '%s' AND %s = '%s'";

    /**
     * Query to select contacts by phone number.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_PHONE_NUMBER =
            "SELECT %s FROM %s INNER JOIN %s ON %s = %s WHERE %s LIKE ? AND %s = ?  ORDER BY %s "
                    + "COLLATE NOCASE ASC";

    /**
     * Query to select matching contact by phone number.
     */
    private static final String QUERY_SELECT_CONTACTS_BY_PHONE_NUMBER_CALL =
            "SELECT %s FROM %s INNER JOIN %s ON %s = %s WHERE %s LIKE ? AND %s = ? ORDER BY %s "
                    + "COLLATE NOCASE ASC";

    /**
     * Query to get exact contact by phone number.
     */
    private static final String QUERY_SELECT_EXACT_CONTACT_BY_PHONE_NUMBER_CALL =
            "SELECT %s FROM %s INNER JOIN %s ON %s = %s WHERE %s = ? AND %s = ? ORDER BY %s "
                    + "COLLATE NOCASE ASC";

    /**
     * Query to select next available characters of contacts condition
     */
    private static final String QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS_CONDITION =
            "  FROM %s INNER JOIN %s ON %s = %s ";

    /**
     * Query to select next available characters of contacts based on the search text
     */
    private static final String QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS =
            "SELECT DISTINCT %s FROM ("
                    + "SELECT DISTINCT"
                    + "    1, "
                    + "    SUBSTR(%s, INSTR(LOWER(%s), LOWER(?)) + length(?), ?) %s"
                    + QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS_CONDITION
                    + "  WHERE %s like ? AND %s = ? UNION ALL SELECT DISTINCT"
                    + "    2, "
                    + "    SUBSTR(%s, INSTR(LOWER(%s), LOWER(?)) + length(?), ?) %s"
                    + QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS_CONDITION
                    + "  WHERE %s like ? AND %s = ? UNION ALL SELECT DISTINCT"
                    + "    3, "
                    + "    SUBSTR(COALESCE(%s,'') || %s || COALESCE(%s,''), INSTR(LOWER(COALESCE(%s,'')"
                    + " || %s || COALESCE(%s,'')), LOWER(?)) + length(?), ?) %s"
                    + QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS_CONDITION
                    + "  WHERE COALESCE(%s,'') || %s || COALESCE(%s,'') like ? AND %s = ?"
                    + ")";

    /**
     * Column name to keep the Next available character of contact name
     */
    private static final String COLUMN_CONTACTS_NAME_NEXT_CHAR = "NextChar";

    /**
     *  Query to get first character and its the count in the DB.
     */
    private static final String QUERY_SELECT_CONTACT_COUNT_FOR_EACH_CHARACTERS_JUMP =
            "select distinct upper( substr (%s, 1, 1)) %s , count  (*) %s "
                    + " from ( "
                    + " select  %s  from %s inner join %s on %s = %s where %s in (select %s from  %s "
                    + "inner join %s on %s = %s where %s is not '' and %s = '%s' and %s = '%s') and %s = '%s' "
                    + " union all select  %s from (select %s, min(%s)  from %s inner join %s on %s = %s where %s"
                    + " in (select  %s from  %s  inner join %s on %s = %s  "
                    + " where %s is '' and  %s = '%s' and %s = '%s') and %s = '%s' GROUP BY %s) "
                    + " ) "
                    + " group by  upper( substr (%s, 1, 1)) ";

    /**
     * Represents the column title for abc jump table.
     */
    private static  final String CONTACT_CHARACTER = "character";
    private static  final String CONTACT_COUNT = "count";

    /**
     *  Empty string
     */
    private static final String EMPTY_STRING = "";

    /**
     * Regex string for replacing special characters
     */
    private static final String REGEX_STRING = "[\\D]";

    /**
     * Query selection to delete contacts info from Data table
     */
    private static final String SELECTION_CLAUSE_TO_DELETE_CONTACTS_DATA = "%s IN ( %s )";

    /**
     * Query selection to greyout shortcuts info from Data table
     */
    private static final String SELECTION_CLAUSE_TO_GET_SHORTCUT_TO_GRAYOUT = "SELECT DISTINCT(%s) "
            + " FROM %s INNER JOIN %s where %s = '%s' AND %s IN ( %s ) AND %s IS NOT NULL";

    /**
     * Query to remove contact images for ids
     */
    private static final String QUERY_REMOVE_IMAGE_OF_CONTACTS =
            "UPDATE %s SET %s = %s where  %s IN ( %s )";

    private static final String REGEX_SPLIT = "(?!^)";

    /**
     * Static instance of ContactDbHelper class
     */
    private static ContactsDbHelper sDbInstance;

    /**
     * Instance of SQLiteDatabase.
     */
    private static SQLiteDatabase sSqLiteDatabase;

    /**
     * Instance of context
     */
    private static Context sContext;

    /**
     * Instance of market area
     */
    private static int sMarketArea;

    /**
     * Instance of CountryCode
     */
    private static int sCountryCode;

    /**
     * Instance of Log dog
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of ChineseToPinyinConverter
     */
    private static ChineseToPinyinConverter sChineseToPinyinConverter;

    /**
     * Hashmap used for storing list position.
     */
    private HashMap<Integer, Integer> mListPositionMap = new HashMap<>();

    /**
     * Hashmap to keep list of characters for abc jump keyboard
     */
    private HashMap<String, List<String>> mAbcCharactersListMap = new HashMap<>();

    /**
     * @brief Constructor
     * @param context : Application context object
     */
    private ContactsDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        TraceLog.entryLog();
        init();
        TraceLog.exitLog();
    }

    /**
     * @brief Static method to get ContactsHelper instance
     * @param context : Application context object
     * @return ContactsHelper instance
     */
    public static synchronized ContactsDbHelper getDbInstance(Context context) {
        TraceLog.entryLog();
        sContext = context;
        if (sDbInstance == null) {
            sMarketArea = PhoneServiceUtilities.getMarketArea();
            sCountryCode = PhoneServiceUtilities.getCountryCode();
            sChineseToPinyinConverter = ChineseToPinyinConverter.getInstance();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "New instance created");
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_NEW_INSTANCE_CREATED);
            sDbInstance = new ContactsDbHelper(context);
        }
        TraceLog.exitLog();
        return sDbInstance;
    }

    /**
     * @brief Static method to reset ContactsHelper instance
     * @param context : Application context object
     */
    public static synchronized void resetDbHelperInstance(Context context) {
        TraceLog.entryLog();
        if (sSqLiteDatabase != null) {
            sSqLiteDatabase.close();
            sSqLiteDatabase = null;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "instance resetted");
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_INSTANCE_RESET);
        sDbInstance = new ContactsDbHelper(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called when the database is first created.
     * @param db : Instance of SQLiteDatabase.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        TraceLog.entryLog();
        // Query to create Accounts table
        String createAccountsTable = String.format(QUERY_CREATE_ACCOUNTS_TABLE,
                PhoneServiceConstants.TableName.ACCOUNTS,
                PhoneServiceConstants.AccountsColumn.ID,
                PhoneServiceConstants.AccountsColumn.ACCOUNT_NAME,
                PhoneServiceConstants.AccountsColumn.ACCOUNT_TYPE);
        db.execSQL(createAccountsTable);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Account Table created");
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_ACC_TABLE_CREATED,
                "ContactsDbHelper onCreate Account Table created");

        // Query to create RawContacts table
        // NORMALISED_DISPLAY_NAME is added to keep normalised value of contact name - CACDF-32030
        String createRawContactsTable = String.format(QUERY_CREATE_RAW_CONTACTS_TABLE_FOR_VARIANT,
                PhoneServiceConstants.TableName.RAW_CONTACTS,
                PhoneServiceConstants.RawContactsColumn.ID,
                PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE,
                PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME,
                PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                PhoneServiceConstants.RawContactsColumn.MIDDLE_NAME,

                PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME,
                PhoneServiceConstants.RawContactsColumn.PHONETIC_GIVEN_NAME,
                PhoneServiceConstants.RawContactsColumn.PHONETIC_MIDDLE_NAME,
                PhoneServiceConstants.RawContactsColumn.PHONETIC_FAMILY_NAME);
        db.execSQL(createRawContactsTable);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "RawContacts Table created");
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_RAW_CONTACTS_TABLE_CREATED,
                "ContactsDbHelper onCreate RawContacts Table created");

        // Query to create Data table
        //For 8.4, 10.1L1 12 inch variants, we have some extra columns to support search on APAC Market
        String createDataTable = String.format(QUERY_CREATE_DATA_TABLE_FOR_VARIANT,
                PhoneServiceConstants.TableName.DATA,
                DataColumn.ID,
                DataColumn.MIME_TYPE,
                DataColumn.RAW_CONTACT_ID,
                DataColumn.DATA1,
                DataColumn.DATA2,
                DataColumn.DATA3,
                DataColumn.DATA5,
                DataColumn.PHONETIC_FIRST_NAME,
                DataColumn.PHONETIC_SECOND_NAME,
                DataColumn.PHONETIC_LAST_NAME,
                DataColumn.DATA15,
                DataColumn.IS_FAVORITE,
                DataColumn.IS_SHORTCUT,
                DataColumn.SHORTCUT_ID,
                DataColumn.FAVORITE_POSITION,
                DataColumn.KEYWORDS,
                DataColumn.PHONETIC_NAME_STYLE,
                DataColumn.PHONETIC_DISPLAY_NAME,
                DataColumn.PINYIN,
                DataColumn.LANGUAGE_TYPE,
                DataColumn.SECONDARY_DISPLAY_NAME,
                DataColumn.INDEX_NAME,
                DataColumn.RAW_CONTACT_ID,
                PhoneServiceConstants.TableName.RAW_CONTACTS,
                PhoneServiceConstants.RawContactsColumn.CONTACT_ID);
        db.execSQL(createDataTable);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Data Table created");
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_DATA_TABLE_CREATED,
                "ContactsDbHelper onCreate Data Table created");

        TraceLog.exitLog();
    }

    /**
     * @brief Method to upgrade Phonebook database.
     * @param db         : Instance of SQLiteDatabase.
     * @param oldVersion : Old version.
     * @param newVersion : New version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        TraceLog.entryLog();
        String dropAccountsTable = String.format(QUERY_DROP_TABLE,
                PhoneServiceConstants.TableName.ACCOUNTS);
        db.execSQL(dropAccountsTable);
        String dropRawContactsTable = String.format(QUERY_DROP_TABLE,
                PhoneServiceConstants.TableName.RAW_CONTACTS);
        db.execSQL(dropRawContactsTable);
        String dropDataTable = String.format(QUERY_DROP_TABLE,
                PhoneServiceConstants.TableName.DATA);
        db.execSQL(dropDataTable);
        onCreate(db);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to insert contact list to DB
     * @param contactEntryList : Contact Entry list
     * @param accountName      : Connected device address
     */
    public void insertContactList(List<ContactEntry> contactEntryList, String accountName) {
        TraceLog.entryLog();
        try {
            if (contactEntryList != null && accountName != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phonebook list size : "
                        + contactEntryList.size());
                sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_INS_CONTACT_LIST_SIZE,
                        contactEntryList.size());
                sMarketArea = PhoneServiceUtilities.getMarketArea();
                sCountryCode = PhoneServiceUtilities.getCountryCode();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "MarketArea "
                        + sMarketArea + "country" + sCountryCode);
                SQLiteDatabase db = getSqLiteDbInstance();
                if (db != null && db.isOpen()
                        && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)
                        && isTableExists(PhoneServiceConstants.TableName.DATA)) {
                    db.beginTransaction();
                    for (ContactEntry entry : contactEntryList) {
                        ContentValues rawContact = new ContentValues();
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME, accountName);
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.CONTACT_ID, entry.getContactId());
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE, entry.hashCode());
                        //CACDF-30142 : Sort the search result as Localized and ASC based on Display Name.
                        // Display Name is the combination of First Name and Last Name
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME,
                                PhoneServiceUtilities.getContactNameForRegion(
                                        sMarketArea, entry.getContactName().getGivenName(),
                                        entry.getContactName().getFamilyName()));
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.GIVEN_NAME, entry.getContactName()
                                .getGivenName());
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.FAMILY_NAME, entry.getContactName()
                                .getFamilyName());
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.MIDDLE_NAME, entry.getContactName()
                                .getMiddleName());
                        rawContact.put(PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME,
                                getNormalisedSearchText(PhoneServiceUtilities.getContactNameForRegion(
                                        sMarketArea, entry.getContactName().getGivenName(),
                                        entry.getContactName().getFamilyName())));
                        if (sMarketArea == MARKET_TYPE_APAC) {
                            rawContact.put(PhoneServiceConstants.RawContactsColumn.PHONETIC_FAMILY_NAME,
                                    entry.getContactName()
                                            .getPhoneticFamilyName());
                            rawContact.put(PhoneServiceConstants.RawContactsColumn.PHONETIC_GIVEN_NAME,
                                    entry.getContactName()
                                            .getPhoneticGivenName());
                            rawContact.put(PhoneServiceConstants.RawContactsColumn.PHONETIC_MIDDLE_NAME,
                                    entry.getContactName()
                                            .getPhoneticMiddleName());
                        }
                        db.insert(PhoneServiceConstants.TableName.RAW_CONTACTS, null, rawContact);

                        ContentValues name = new ContentValues();
                        name.put(DataColumn.RAW_CONTACT_ID, entry.getContactId());
                        name.put(DataColumn.MIME_TYPE, PhoneServiceConstants.MimeType.NAME);
                        String displayName = PhoneServiceUtilities.getContactNameForRegion(
                                sMarketArea, entry.getContactName().getGivenName(),
                                entry.getContactName().getFamilyName());
                        name.put(StructuredName.DISPLAY_NAME, displayName);
                        name.put(StructuredName.GIVEN_NAME,
                                entry.getContactName().getGivenName());
                        name.put(StructuredName.FAMILY_NAME,
                                entry.getContactName().getFamilyName());
                        name.put(StructuredName.MIDDLE_NAME,
                                entry.getContactName().getMiddleName());
                        if (sMarketArea == MARKET_TYPE_APAC) {
                            String phoneticDisplayName = PhoneServiceConstants.EMPTY_STRING;
                            String pinyinName = PhoneServiceConstants.EMPTY_STRING;
                            name.put(StructuredName.PHONETIC_GIVEN_NAME,
                                    entry.getContactName().getPhoneticGivenName());
                            name.put(StructuredName.PHONETIC_FAMILY_NAME,
                                    entry.getContactName().getPhoneticFamilyName());
                            name.put(StructuredName.PHONETIC_MIDDLE_NAME,
                                    entry.getContactName().getPhoneticMiddleName());
                            String secondaryDisplayName = getSecondaryDisplayName(entry.getContactName().getGivenName(),
                                    entry.getContactName().getFamilyName());
                            name.put(StructuredName.PHONETIC_NAME_STYLE,
                                    entry.getContactName().getPhoneticNameStyle());
                            if (entry.getContactName().getPhoneticNameStyle()
                                    == PhoneServiceConstants.JAPANESE_PHONETIC_NAME_STYLE) {
                                phoneticDisplayName = getPhoneticDisplayName(
                                        entry.getContactName().getPhoneticGivenName(),
                                        entry.getContactName().getPhoneticFamilyName());
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "phoneticDisplayName : " + phoneticDisplayName);
                                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                .PS_CDH_INS_CONTACT_LIST_PHONETIC_DISPLAY_NAME,
                                        phoneticDisplayName, Log.INFO);
                                // To get the index characters in APAC market, we have to parse through
                                // pinyin, phonetic and normal given names of a contact. So in-order to
                                // make that process easy, we are combining all these values
                                // to a single column index_name

                                if (phoneticDisplayName != null && !phoneticDisplayName.isEmpty()) {
                                    name.put(DataColumn.INDEX_NAME, phoneticDisplayName.trim());
                                } else {
                                    if (secondaryDisplayName != null) {
                                        name.put(DataColumn.INDEX_NAME, secondaryDisplayName.trim());
                                    } else {
                                        name.put(DataColumn.INDEX_NAME, PhoneServiceConstants.EMPTY_STRING);
                                    }
                                }
                            }
                            if (entry.getContactName().getPhoneticNameStyle()
                                    == PhoneServiceConstants.CHINESE_PHONETIC_NAME_STYLE) {
                                pinyinName = getPhoneticDisplayName(
                                        entry.getContactName().getPhoneticGivenName(),
                                        entry.getContactName().getPhoneticFamilyName());
                                if (secondaryDisplayName != null
                                        && (pinyinName == null || pinyinName.isEmpty())) {
                                    name.put(DataColumn.INDEX_NAME, secondaryDisplayName.trim());
                                } else {
                                    name.put(DataColumn.INDEX_NAME, pinyinName.trim());
                                }
                            } else if (PhoneServiceUtilities.hasKoreanSubString(displayName)) {
                                //For Korean country, we have to split the Korean names to Initials
                                // in order to meet the search requirements
                                List<String> keywords = PhoneServiceUtilities.getKoreanKeywords(displayName);
                                name.put(DataColumn.KEYWORDS, String.join(EMPTY_STRING, keywords));
                                name.put(DataColumn.INDEX_NAME, String.join(EMPTY_STRING, keywords).trim());
                            } else {
                                if (PhoneServiceUtilities.hasChineseSubString(secondaryDisplayName)) {
                                    if (sChineseToPinyinConverter != null) {
                                        pinyinName = sChineseToPinyinConverter.transliterate(secondaryDisplayName);
                                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                                "Pinyin of " + secondaryDisplayName + " is : " + pinyinName);
                                        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                        .PS_CONTACT_DB_HELPER_INSERT_CONTACTS_LIST_PINYIN_NAME,
                                                pinyinName, Log.INFO);
                                    }
                                } else {
                                    pinyinName = secondaryDisplayName;
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "pinyin field : " + pinyinName);
                                }

                                if (pinyinName != null && !pinyinName.isEmpty()) {
                                    name.put(DataColumn.INDEX_NAME, pinyinName.trim());
                                } else {
                                    if (secondaryDisplayName != null) {
                                        name.put(DataColumn.INDEX_NAME, secondaryDisplayName.trim());
                                    } else {
                                        name.put(DataColumn.INDEX_NAME, PhoneServiceConstants.EMPTY_STRING);
                                    }
                                }
                            }
                            if (displayName.isEmpty()
                                    && (secondaryDisplayName == null || secondaryDisplayName.isEmpty())
                                    && (phoneticDisplayName == null || phoneticDisplayName.isEmpty())
                                    && entry.getContactNumbers() != null
                                    && !entry.getContactNumbers().isEmpty() && entry.getContactNumbers()
                                    .get(PhoneServiceConstants.DEFAULT_INDEX_ZERO) != null) {
                                //if the contact doesn't have any name (normal name, phonetic or pinyin),
                                // and only number is saved, we are taking the first number as index name
                                name.put(DataColumn.INDEX_NAME, entry.getContactNumbers()
                                        .get(PhoneServiceConstants.DEFAULT_INDEX_ZERO).getNumber());
                            }
                            name.put(StructuredName.PHONETIC_DISPLAY_NAME, phoneticDisplayName);
                            name.put(StructuredName.PINYIN_NAME, pinyinName);
                            name.put(StructuredName.SECONDARY_DISPLAY_NAME, secondaryDisplayName);
                            name.put(StructuredName.LANGUAGE_TYPE, entry.getContactName().getLanguageTYpe());
                        }
                        db.insert(PhoneServiceConstants.TableName.DATA, null, name);

                        ContentValues phone;
                        for (ContactNumber number : entry.getContactNumbers()) {
                            phone = new ContentValues();
                            phone.put(DataColumn.RAW_CONTACT_ID, entry.getContactId());
                            phone.put(DataColumn.MIME_TYPE, PhoneServiceConstants.MimeType.NUMBER);
                            phone.put(Phone.TYPE, number.getType());
                            phone.put(Phone.NUMBER, number.getNumber());
                            /*  Used to set the favourites position from cache,
                             *  if the number is added as favourite contact earlier
                             *  Fix done as part of CACDF-51011
                             */
                            if (number.isFavorite()) {
                                phone.put(DataColumn.IS_FAVORITE, PhoneServiceConstants.DEFAULT_VALUE_ONE);
                                phone.put(DataColumn.FAVORITE_POSITION, number.getFavoritePosition());
                            } else {
                                phone.put(DataColumn.IS_FAVORITE, PhoneServiceConstants.DEFAULT_VALUE_ZERO);
                            }
                            ////CACDF-145387: fix to retain the shortcut data from cache
                            if (number.isShortcut()) {
                                phone.put(DataColumn.IS_SHORTCUT, PhoneServiceConstants.DEFAULT_VALUE_ONE);
                                phone.put(DataColumn.SHORTCUT_ID, number.getShortcutId());
                            } else {
                                phone.put(DataColumn.IS_SHORTCUT, PhoneServiceConstants.DEFAULT_INDEX_ZERO);
                            }
                            db.insert(PhoneServiceConstants.TableName.DATA, null, phone);
                        }
                        byte[] contactImage = entry.getContactImage();
                        if (contactImage != null && contactImage.length > PhoneServiceConstants.COUNT_ZERO) {
                            ContentValues photo = new ContentValues();
                            photo.put(DataColumn.RAW_CONTACT_ID, entry.getContactId());
                            photo.put(DataColumn.MIME_TYPE,
                                    PhoneServiceConstants.MimeType.PHOTO);
                            photo.put(Photo.CONTACT_PHOTO, contactImage);
                            db.insert(PhoneServiceConstants.TableName.DATA, null, photo);
                        }
                    }
                    db.setTransactionSuccessful();
                    db.endTransaction();
                }
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_ICL_CNTCT_ENTRY_LIST_NULL);
            }
        } catch (SQLiteException sqliteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG + " insertContactList ", sqliteException);
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_ICT_EXCEPTION,
                    sqliteException.getMessage());
            resetDbInstanceOnException();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get normalised display name for a given name.
     * @param text : represents the display name
     * @return String : returns normalised display name.
     */
    private String getNormalisedSearchText(String text) {
        TraceLog.entryLog();
        String normalisedName = PhoneServiceConstants.EMPTY_CONTACT_NAME;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "display name " + normalisedName);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "text " + text);
        if (text != null) {
            normalisedName = Normalizer.normalize(text, Normalizer.Form.NFD);
            //Using regex the special characted is being converted to normaliased text
            normalisedName = normalisedName.replaceAll(PhoneServiceConstants.NORMALIZATION_REGEX_CHARACTERS,
                    PhoneServiceConstants.EMPTY_STRING);
        } else  {
            sLoggerInstance.warn(PhoneServiceLogIds.PS_DBHELPER_NORMALISED_DISPLAY_NULL);
        }
        TraceLog.exitLog();
        return normalisedName;
    }

    /**
     * @brief Method to get display name with given first name and last name
     * @param givenName : represents the first name
     * @param familyName : represents the last name
     * @return String : returns the display name.
     */
    private String getDisplayName(String givenName, String familyName) {
        TraceLog.entryLog();
        String displayName;

        //CACDF-30142 : OP-1161 - [HMI] - Phonebook contacts is not in alphabetic order
        // Combine both first name and last name to set display name
        // Fix for market area need to be added
        if (!givenName.isEmpty()) {
            if (!familyName.isEmpty()) {
                displayName = givenName + " " + familyName;
            } else {
                displayName = givenName;
            }
        } else {
            displayName = familyName;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PhoneService Contact DB " + givenName + "fam " + familyName);
        TraceLog.exitLog();
        return displayName;
    }

    /**
     * @brief Method to get display name with given first name and last name
     * @param phoneticGivenName : represents the first name
     * @param phoneticFamilyName : represents the last name
     * @return String : returns the display name.
     */
    private String getPhoneticDisplayName(String phoneticGivenName, String phoneticFamilyName) {
        TraceLog.entryLog();
        String primarySortKey;
        if (null == phoneticGivenName) {
            phoneticGivenName = PhoneServiceConstants.EMPTY_STRING;
        }
        if (null == phoneticFamilyName) {
            phoneticFamilyName = PhoneServiceConstants.EMPTY_STRING;
        }
        if (!phoneticGivenName.isEmpty()) {
            if (!phoneticFamilyName.isEmpty()) {
                primarySortKey = phoneticFamilyName + phoneticGivenName;
            } else {
                primarySortKey = phoneticGivenName;
            }
        } else {
            primarySortKey = phoneticFamilyName;
        }
        String phoneticDisplayName = primarySortKey.replaceAll("\\s",
                PhoneServiceConstants.EMPTY_STRING);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getSecondaryDisplayName" + phoneticGivenName + "fam " + phoneticFamilyName);
        TraceLog.exitLog();
        return phoneticDisplayName;
    }

    /**
     * @brief Method to get display name with given first name and last name
     * @param givenName : represents the first name
     * @param familyName : represents the last name
     * @return String : returns the display name.
     */
    private String getSecondaryDisplayName(String givenName, String familyName) {
        TraceLog.entryLog();
        String secondarySortKey;
        if (null == givenName) {
            givenName = PhoneServiceConstants.EMPTY_STRING;
        }
        if (null == familyName) {
            familyName = PhoneServiceConstants.EMPTY_STRING;
        }
        if (!givenName.isEmpty()) {
            if (!familyName.isEmpty()) {
                secondarySortKey = familyName + givenName;
            } else {
                secondarySortKey = givenName;
            }
        } else {
            secondarySortKey = familyName;
        }
        String secondaryDisplayName = secondarySortKey.replaceAll("\\s",
                PhoneServiceConstants.EMPTY_STRING);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getSecondaryDisplayName" + givenName + "fam " + familyName);
        TraceLog.exitLog();
        return secondaryDisplayName;
    }


    /**
     * @brief Function used to delete phone data of the specified device
     * @param deviceId : Device address whose data has to be deleted
     */
    public void deletePhoneData(String deviceId) {
        TraceLog.entryLog();

        if (deviceId != null) {
            SQLiteDatabase db = getSqLiteDbInstance();

            if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {

                //Get raw contacts avalable in deviceID
                List<Integer> contactIdList = getContactIdListForDevice(deviceId);
                removeContactsFromData(contactIdList);

                int rowsDeleted = db.delete(PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME
                                + "='" + deviceId + "'", null);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "ContactsDbHelper_deletePhoneData()_No of rows deleted : " + rowsDeleted);
                sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_DEL_PHONE_DATA_ROW_COUNT,
                        rowsDeleted);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get existing contact list from DB
     * @param accountName : Device address
     * @return List&lt;ContactEntry&gt;
     */
    public List<ContactEntry> getExistingContactList(String accountName, int marketArea, int countryCode) {
        TraceLog.entryLog();

        List<Integer> existingContactIdList;
        existingContactIdList = getContactIdListForDevice(accountName);
        List<ContactEntry> contactEntryList = getContactListFromId(existingContactIdList, marketArea, countryCode);

        TraceLog.exitLog();
        return contactEntryList;
    }

    /**
     * @brief To get the search list based on search text.
     * @param deviceId   : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the type of search.
     * @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    public List<ContactEntry> getSearchResult(String deviceId, String searchText, int searchType) {
        TraceLog.entryLog();
        List<ContactEntry> searchList = new ArrayList<>();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId : "
                + deviceId + " searchText " + searchText + " searchType " + searchType);
        sMarketArea = PhoneServiceUtilities.getMarketArea();
        sCountryCode = PhoneServiceUtilities.getCountryCode();
        /* CACDF-77463:Empty space doesn't need to be searched,empty searchList will be returned in this case*/
        if (deviceId != null && searchText != null && !searchText.trim().isEmpty()
                && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)
                && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_DEVICE_ID,
                    deviceId);
            String queryToGetSearchResult = PhoneServiceConstants.STRING_EMPTY;
            String[] selectionArgs = null;
            String[] selectionColumns = {DataColumn.RAW_CONTACT_ID, DataColumn.DATA1, DataColumn.DATA2,
                DataColumn.MIME_TYPE,
                PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME,
                PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                PhoneServiceConstants.RawContactsColumn.MIDDLE_NAME,
                PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME};
            if (searchType == SearchType.SEARCH_BY_NUMBER) {
                queryToGetSearchResult = String.format(QUERY_SELECT_CONTACTS_BY_PHONE_NUMBER,
                        TextUtils.join(",", selectionColumns),
                        PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.TableName.DATA,
                        PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                        DataColumn.RAW_CONTACT_ID,
                        DataColumn.DATA1,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                        PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME);
                selectionArgs = new String[]{searchText + PhoneServiceConstants.PERCENTAGE_SYMBOL, deviceId};
            } else if (searchType == SearchType.SEARCH_BY_NAME) {
                if (sMarketArea == MARKET_TYPE_APAC) {
                    //For APAC market we are creating the query based on Country code
                    int localeFromText = PhoneServiceUtilities.getApacCountryForSearchBasedOnText(searchText);
                    int originalCountry = (localeFromText == PhoneServiceConstants.INVALID_COUNTRY_CODE)
                            ? sCountryCode : localeFromText;
                    queryToGetSearchResult = getQueryForSearchApacMarket(originalCountry, searchText);
                    if ((queryToGetSearchResult != null && !queryToGetSearchResult.isEmpty())) {
                        selectionArgs = getSelectionArgsForApacMarket(originalCountry, searchText, deviceId);

                    } else {
                        //if query based on country code is empty, default query for search should be executed
                        queryToGetSearchResult = String.format(QUERY_SELECT_CONTACTS_BY_NAME,
                                TextUtils.join(PhoneServiceConstants.RECENT_COMMA, selectionColumns),
                                PhoneServiceConstants.TableName.DATA,
                                PhoneServiceConstants.TableName.RAW_CONTACTS,
                                PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                                DataColumn.RAW_CONTACT_ID,
                                DataColumn.DATA1, PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                                DataColumn.MIME_TYPE,
                                PhoneServiceConstants.MimeType.NAME,
                                DataColumn.DATA1, DataColumn.DATA1);
                        selectionArgs = new String[]{PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText
                                + PhoneServiceConstants.PERCENTAGE_SYMBOL, deviceId};
                    }
                } else {
                    //CACDF-30142 : Sort the search result as Localized and ASC based on Display Name.
                    // Display Name is the combination of First Name and Last Name
                    queryToGetSearchResult = String.format(QUERY_SELECT_CONTACTS_BY_NAME,
                            TextUtils.join(",", selectionColumns),
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                            DataColumn.MIME_TYPE,
                            PhoneServiceConstants.MimeType.NAME,
                            PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME,
                            PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME);
                    searchText = getNormalisedSearchText(searchText);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " NormalisedDisplayName  : "
                            + searchText);
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_DBHELPER_SEARCH_TEXT,
                            searchText, Log.INFO);
                    selectionArgs = new String[]{PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText
                            + PhoneServiceConstants.PERCENTAGE_SYMBOL, deviceId};
                }
            } else {
                //do nothing
            }
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_QUERY,
                    queryToGetSearchResult);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  queryToGetSearchResult);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Args " + Arrays.toString(selectionArgs));

            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                Cursor cursor = db.rawQuery(queryToGetSearchResult, selectionArgs);
                try {
                    if ((cursor != null) && !cursor.isClosed()) {
                        if (cursor.moveToFirst()) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "searchType " + searchType);
                            sLoggerInstance.info(PhoneServiceLogIds
                                            .PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_SEARCH_TYPE,
                                    searchType);
                            switch (searchType) {
                                case SearchType.SEARCH_BY_NUMBER:
                                    searchList = getSearchListByNumber(cursor);
                                    break;

                                case SearchType.SEARCH_BY_NAME:
                                    searchList = getSearchListByName(cursor, searchText,
                                            sMarketArea);
                                    break;

                                default:
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Invalid search type "
                                            + searchType);
                                    break;
                            }
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds
                                            .PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_MOV_TO_FRST_FALSE);
                        }
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_CURSOR_NULL);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSR_DVC_ID_OR_SRCH_TXT_NULL);
        }


        TraceLog.exitLog();
        return searchList;
    }

    /**
     * @brief To get the selection arguments for search in  APAC market for WL variant.
     * @param countryCode : country code
     * @param searchText : text to be searched
     * @param deviceId : device address
     * @return String; :Selection arguments on Market and country.
     */
    private String[] getSelectionArgsForApacMarket(int countryCode, String searchText, String deviceId) {
        TraceLog.entryLog();
        String[] selectionArgs = new String[]{PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText
                + PhoneServiceConstants.PERCENTAGE_SYMBOL, deviceId};
        String selectionString = PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText
                + PhoneServiceConstants.PERCENTAGE_SYMBOL;
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.CONTACTS_DB_HELPER_ARGS_FOR_APAC_PARAMETERS,
                 " Text " + searchText, Log.INFO);
        sLoggerInstance.info(PhoneServiceLogIds.CONTACTS_DB_HLPR_ARGS_FOR_APAC_PARAMS_COUNTRY_CODE,
                "Country " + countryCode);
        if (countryCode == EmergencyConstants.COUNTRY_CODE_JAPAN) {
            selectionArgs = new String[]{selectionString, selectionString, selectionString, selectionString, deviceId};
        } else if (countryCode == EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND) {
            //For chinese market we have to search the whole word given as well as with a combination of string
            // with given input split into characters
            ArrayList<String> selectionList = new ArrayList<>();
            selectionList.add(selectionString);
            selectionList.add(selectionString);
            selectionList.add(selectionString);
            selectionList.add(selectionString);
            selectionList.add(selectionString);
            String concatString;
            String[] chineseCharacters = searchText.trim().split(REGEX_SPLIT);
            if (chineseCharacters != null && chineseCharacters.length
                    > PhoneServiceConstants.COUNT_ZERO) {
                concatString = PhoneServiceConstants.PERCENTAGE_SYMBOL;
                for (int index = PhoneServiceConstants.COUNT_ZERO; index < chineseCharacters.length; index++) {
                    concatString = concatString + chineseCharacters[index] + PhoneServiceConstants.PERCENTAGE_SYMBOL;
                }
                selectionList.add(concatString);
                selectionList.add(concatString);
                selectionList.add(concatString);
                selectionList.add(concatString);
                selectionList.add(concatString);
            }
            selectionList.add(selectionString);
            selectionList.add(deviceId);
            selectionArgs = selectionList.toArray(new String[selectionList.size()]);
        } else if (countryCode == EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA
                || countryCode == EmergencyConstants.COUNTRY_CODE_NORTH_KOREA) {
            // For Korean, we split given input into characters and find initials to do combination search
            String[] koreanCharacters = searchText.trim().split(REGEX_SPLIT);
            ArrayList<String> selectionList = new ArrayList<>();
            selectionList.add(deviceId);
            for (int index = PhoneServiceConstants.COUNT_ZERO; index < koreanCharacters.length; index++) {
                selectionList.add(selectionString);
                selectionList.add(selectionString);
            }
            selectionArgs = selectionList.toArray(new String[selectionList.size()]);

        } else {
            // Do Nothing
        }
        sLoggerInstance.info(PhoneServiceLogIds.APAC_MARKET_SLCTN_ARG_COUNTRY_CODE, countryCode);
        TraceLog.exitLog();

        return selectionArgs;
    }


    /**
     * @brief Method to get Query for search in APAC Market.
     * @param countryCode : country code.
     * @param searchText : text to search.
     * @return String; : Query based on country in APAC market.
     */
    private String getQueryForSearchApacMarket(int countryCode, String searchText) {
        TraceLog.entryLog();
        String query;
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.CONTACTS_DB_HELPER_QUERY_FOR_APAC_PARAMETERS,
                "Country " + countryCode + " Text " + searchText, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "Country " + countryCode + " Text " + searchText);
        sLoggerInstance.info(PhoneServiceLogIds.APAC_MARKET_QUERY_COUNTRY_CODE, countryCode);
        String[] selectionColumns = {DataColumn.RAW_CONTACT_ID, DataColumn.DATA1, DataColumn.DATA2,
            DataColumn.MIME_TYPE, PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME,
            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
            PhoneServiceConstants.RawContactsColumn.MIDDLE_NAME,
            PhoneServiceConstants.RawContactsColumn.PHONETIC_GIVEN_NAME,
            PhoneServiceConstants.RawContactsColumn.PHONETIC_MIDDLE_NAME,
            PhoneServiceConstants.RawContactsColumn.PHONETIC_FAMILY_NAME,
            DataColumn.PHONETIC_DISPLAY_NAME, DataColumn.PINYIN, DataColumn.SECONDARY_DISPLAY_NAME,
            PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME};
        if (countryCode == EmergencyConstants.COUNTRY_CODE_JAPAN) {
            query = String.format(QUERY_SELECT_CONTACTS_BY_NAME_JAPAN,
                    TextUtils.join(PhoneServiceConstants.RECENT_COMMA, selectionColumns),
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    DataColumn.DATA3,
                    DataColumn.DATA2,
                    DataColumn.DATA3,
                    DataColumn.DATA2,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    PhoneServiceConstants.RawContactsColumn.GIVEN_NAME);
        } else if (countryCode == EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND) {
            query = String.format(QUERY_SELECT_CONTACTS_BY_NAME_CHINA,
                    TextUtils.join(PhoneServiceConstants.RECENT_COMMA, selectionColumns),
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    DataColumn.PINYIN,
                    DataColumn.DATA2,
                    DataColumn.DATA3,
                    DataColumn.DATA2,
                    DataColumn.DATA3,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    DataColumn.PINYIN,
                    DataColumn.DATA2,
                    DataColumn.DATA3,
                    DataColumn.DATA2,
                    DataColumn.DATA3,
                    DataColumn.PHONETIC_LAST_NAME,
                    DataColumn.PHONETIC_FIRST_NAME,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    PhoneServiceConstants.RawContactsColumn.GIVEN_NAME);
        } else if (countryCode == EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA
                || countryCode == EmergencyConstants.COUNTRY_CODE_NORTH_KOREA) {
            String queryKorean = "(" + DataColumn.DATA1 + " like ? OR " + DataColumn.KEYWORDS +  " like ? )";
            String[] koreanCharacters = searchText.split(REGEX_SPLIT);
            String repeatString = String.join(EMPTY_STRING, Collections.nCopies(koreanCharacters.length
                            - PhoneServiceConstants.DEFAULT_VALUE_ONE,
                    queryKorean + PhoneServiceConstants.CONST_AND));
            repeatString = repeatString + queryKorean;
            query = String.format(QUERY_SELECT_CONTACTS_BY_NAME_KOREA,
                    TextUtils.join(",", selectionColumns),
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    repeatString,
                    PhoneServiceConstants.RawContactsColumn.GIVEN_NAME);
        } else {
            //Fix for CACDF-85497
            //selection columns with phonetic name included
            query = String.format(QUERY_SELECT_CONTACTS_BY_NAME,
                    TextUtils.join(PhoneServiceConstants.RECENT_COMMA, selectionColumns),
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    DataColumn.DATA1, PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    DataColumn.MIME_TYPE,
                    PhoneServiceConstants.MimeType.NAME,
                    DataColumn.DATA1, DataColumn.DATA1);
        }
        TraceLog.exitLog();
        return query;
    }

    /**
     * @brief Method to get contact data for the given contact Id
     * @param deviceId  : Represents the Id of device
     * @param contactId : The id of contact
     * @return Cursor : Returns a cursor
     */
    public Cursor getContactEntryById(String deviceId, String contactId) {
        TraceLog.entryLog();
        Cursor cursor = null;
        if (isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)
                && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            String[] selectionColumns = {DataColumn.RAW_CONTACT_ID,
                PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME,
                DataColumn.MIME_TYPE, DataColumn.DATA1, DataColumn.DATA2, DataColumn.IS_FAVORITE};
            String queryToGetContactById = String.format(QUERY_SELECT_CONTACTS_BY_CONTACT_ID,
                    TextUtils.join(",", selectionColumns),
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME);
            String[] selectionArgs = new String[]{contactId, deviceId};
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(queryToGetContactById, selectionArgs);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "db is closed or db instance is null ");
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_GET_CONTACT_ENTRY_BY_ID_DB_NULL);
            }
        }
        TraceLog.exitLog();
        return cursor;
    }

    /**
     * @brief Method to query db for next available character of contact names based on the search text
     * @param deviceId      : Represents the device id.
     * @param searchText    : The Search text
     * @param index         : Starting index
     * @param numberOfchars : Number of characters to be fetched
     * @param marketArea    : Represents the market area
     * @return char[]       : an array of characters
     */
    public char[] getNextAvailableCharactersOfContactNames(String deviceId, String searchText,
                                                           int index, int numberOfchars, int marketArea) {
        TraceLog.entryLog();
        char[] nextCharArray = null;
        if ((deviceId != null && searchText != null) || (!TextUtils.isEmpty(searchText))) {

            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GET_NXT_AVLBLE_KEYS_DEVICE_ID,
                    deviceId);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CNTCT_DB_HLPR_GET_NXT_AVLBL_KEYS_SRCH_TXT, searchText, Log.INFO);
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GETNXTAVLBLEKEYS_INDEX_NUM_CHARS,
                    new Integer[]{index, numberOfchars});

            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId = " + deviceId
                    + ", searchText = " + searchText + ", index = " + index + ", numberOfchars = " + numberOfchars);
            String queryToGetNextAvailableCharacters = PhoneServiceConstants.EMPTY_STRING;
            String[] selectionArgs = null;
            String characterList = PhoneServiceConstants.EMPTY_STRING;

            queryToGetNextAvailableCharacters = getQueryBasedOnMarketArea(marketArea);
            selectionArgs = new String[]{searchText, searchText, numberOfchars + PhoneServiceConstants.EMPTY_STRING,
                PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText + PhoneServiceConstants.PERCENTAGE_SYMBOL,
                deviceId, searchText, searchText, numberOfchars + PhoneServiceConstants.EMPTY_STRING,
                PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText + PhoneServiceConstants.PERCENTAGE_SYMBOL,
                deviceId, searchText, searchText, numberOfchars + PhoneServiceConstants.EMPTY_STRING,
                PhoneServiceConstants.PERCENTAGE_SYMBOL + searchText + PhoneServiceConstants.PERCENTAGE_SYMBOL,
                deviceId};

            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "queryToGetNextAvailableCharacters : "
                    + queryToGetNextAvailableCharacters);
            sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_NXT_AVLBLE_KEYS_QUERY,
                    queryToGetNextAvailableCharacters);

            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                Cursor cursor = db.rawQuery(queryToGetNextAvailableCharacters, selectionArgs);
                try {
                    if ((cursor != null) && !cursor.isClosed()) {
                        if (cursor.moveToFirst()) {
                            do {
                                String nextChar = cursor
                                        .getString(cursor.getColumnIndex(COLUMN_CONTACTS_NAME_NEXT_CHAR));
                                characterList += nextChar;
                            } while (cursor.moveToNext());
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "next available keys : " + characterList);
                            sLoggerInstance.info(
                                    PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_NXT_AVLBLE_KEYS_AVLBLE_CHARS,
                                    characterList);
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GNACOCN_CRSR_MOVE_TO_NEXT);
                        }
                        nextCharArray = characterList.toCharArray();
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "Cursor is null");
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GNACOCN_CRSR_NULL);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "invalid search text.");
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GNACOCN_DVC_ID_OR_SRCH_TXT_NULL);
        }
        TraceLog.exitLog();
        return nextCharArray;
    }

    /**
     * @brief Function used to update sqlite database instance.
     */
    public void updateSqliteDatabaseInstance() {
        TraceLog.entryLog();
        if (sSqLiteDatabase != null) {
            sSqLiteDatabase.close();
            sSqLiteDatabase = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get query for selecting next available character in speller based on market area
     * @param marketArea : Represents the market area
     * @return String : query based on given market area
     */
    private String getQueryBasedOnMarketArea(int marketArea) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getQueryBasedOnMarketArea - "
                + "marketArea = " + marketArea);
        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_QUERY_BASED_ON_MARKET_AREA,
                marketArea);
        String query = PhoneServiceConstants.EMPTY_STRING;
        if (isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)
                && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            switch (marketArea) {
                case PhoneServiceConstants.MARKET_TYPE_EMEA:
                case PhoneServiceConstants.MARKET_TYPE_APAC:

                    query = String.format(QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,

                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,

                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            marketArea == PhoneServiceConstants.MARKET_TYPE_APAC
                                    ? PhoneServiceConstants.EMPTY_STRING_FORMAT
                                    : PhoneServiceConstants.SPACE_STRING_FORMAT,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            marketArea == PhoneServiceConstants.MARKET_TYPE_APAC
                                    ? PhoneServiceConstants.EMPTY_STRING_FORMAT
                                    : PhoneServiceConstants.SPACE_STRING_FORMAT,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            marketArea == PhoneServiceConstants.MARKET_TYPE_APAC
                                    ? PhoneServiceConstants.EMPTY_STRING_FORMAT
                                    : PhoneServiceConstants.SPACE_STRING_FORMAT,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME
                    );
                    break;

                case PhoneServiceConstants.MARKET_TYPE_NAFTA:
                case PhoneServiceConstants.MARKET_TYPE_LATAM:
                default:

                    query = String.format(QUERY_SELECT_NEXT_AVAILABLE_CHARACTERS_OF_CONTACTS,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,

                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,

                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.SPACE_STRING_FORMAT,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.SPACE_STRING_FORMAT,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            COLUMN_CONTACTS_NAME_NEXT_CHAR,
                            PhoneServiceConstants.TableName.RAW_CONTACTS,
                            PhoneServiceConstants.TableName.DATA,
                            PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                            DataColumn.RAW_CONTACT_ID,
                            PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                            PhoneServiceConstants.SPACE_STRING_FORMAT,
                            PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                            PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME
                    );
                    break;
            }
        }
        TraceLog.exitLog();
        return query;
    }

    /**
     * @brief Function used to format the phone number.
     * @param number : Represents phone number
     * @return String : Formatted number
     */
    private String formatPhoneNumber(String number) {
        TraceLog.entryLog();
        String digitsOnly = number.replaceAll(REGEX_STRING, PhoneServiceConstants.EMPTY_STRING);
        String formattedNumber;
        if (digitsOnly.length() > PhoneServiceConstants.DEFAULT_SIZE_EIGHT) {
            formattedNumber = digitsOnly.substring(digitsOnly.length() - PhoneServiceConstants.DEFAULT_SIZE_EIGHT);
        } else {
            formattedNumber = digitsOnly;
        }
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                .PS_CNTCT_DB_HLPR_FORMATTED_PH_NUM, formattedNumber, Log.INFO);
        TraceLog.exitLog();
        return formattedNumber;
    }

    /**
     * @brief To get the search list based on phone number and device id.
     * @param deviceId : Represents the device id.
     * @param number   : Represents the phone number.
     * @param isShortcut : boolean flag for search is for make a call shortcut or not.
     * @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    public List<ContactEntry> getSearchResultForNumber(@Nullable String deviceId, @Nullable String number,
                                                       boolean isShortcut) {
        TraceLog.entryLog();
        List<ContactEntry> searchList = new ArrayList<>();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId : "
                + deviceId + " searchText " + number);
        String queryToGetSearchResult;
        String[] selectionArgs;

        if ((deviceId != null) && (number != null) && (!number.isEmpty())
                && isTableExists(PhoneServiceConstants.TableName.DATA)
                && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CONTACT_DB_HELPER_GET_SRCH_RSLT_FOR_NUMBER_PRM_NUM,
                    " number : " + number, Log.INFO);
            sLoggerInstance.info(PhoneServiceLogIds
                            .PS_CONTACT_DB_HELPER_GET_SRCH_RSLT_FOR_NUMBER_PRM_DEV_ID,
                    deviceId + " Device ID :");
            String formattedPhoneNumber = formatPhoneNumber(number);
            String[] selectionColumns = {DataColumn.RAW_CONTACT_ID, DataColumn.MIME_TYPE,
                DataColumn.DATA1, DataColumn.DATA2, DataColumn.IS_FAVORITE,
                PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME,
                PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                PhoneServiceConstants.RawContactsColumn.FAMILY_NAME};
            if ((formattedPhoneNumber.length()) >= PhoneServiceConstants.DEFAULT_SIZE_EIGHT) {
                queryToGetSearchResult = String.format(QUERY_SELECT_CONTACTS_BY_PHONE_NUMBER_CALL,
                        TextUtils.join(",", selectionColumns),
                        PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.TableName.DATA,
                        PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                        DataColumn.RAW_CONTACT_ID,
                        DataColumn.DATA1,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                        PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME);
                selectionArgs = new String[]{PhoneServiceConstants.PERCENTAGE_SYMBOL
                        + formattedPhoneNumber, deviceId};
            } else {
                queryToGetSearchResult = String.format(QUERY_SELECT_EXACT_CONTACT_BY_PHONE_NUMBER_CALL,
                        TextUtils.join(",", selectionColumns),
                        PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.TableName.DATA,
                        PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                        DataColumn.RAW_CONTACT_ID,
                        DataColumn.DATA1,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                        PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME);
                formattedPhoneNumber = isShortcut ? number : formattedPhoneNumber;
                selectionArgs = new String[]{formattedPhoneNumber, deviceId};
            }
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                Cursor cursor = db.rawQuery(queryToGetSearchResult, selectionArgs);
                try {
                    if ((cursor != null) && !cursor.isClosed()) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "cursor = "
                                + cursor.getCount());
                        sLoggerInstance.info(PhoneServiceLogIds
                                        .PHONE_SERVICE_CONTACT_DB_HELPER_GET_SRCH_RES_FOR_NUM_CURSOR_COUNT,
                                cursor.getCount());
                        searchList = getContactDataFromNumber(cursor);
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSRFN_SRCH_CRSR_NULL);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSRFN_DVC_ID_OR_NMBR_NULL);
        }

        TraceLog.exitLog();
        return searchList;

    }

    /**
     * @brief Function used to fetch contact Entry list from available contact ID list
     * @param contactIdList : Contact ID list
     * @return List&lt;ContactEntry&gt;
     */
    private List<ContactEntry> getContactListFromId(List<Integer> contactIdList, int marketArea, int countryCode) {
        TraceLog.entryLog();

        ContactEntry entry;
        LinkedHashMap<Integer, ContactEntry> contactMap = new LinkedHashMap<>();
        ConcurrentHashMap<Integer, ContactEntry> contactDataMap = new ConcurrentHashMap<>();
        ArrayList<ContactEntry> entryList = new ArrayList<>();

        if (contactIdList != null && !contactIdList.isEmpty()
                && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            String[] selectionCols;
            String queryToGetContactsData = null;
            if (marketArea == MARKET_TYPE_APAC) {
                selectionCols = new String[]{DataColumn.DATA1, DataColumn.DATA2, DataColumn.DATA3,
                    DataColumn.DATA5, DataColumn.PHONETIC_FIRST_NAME, DataColumn.PHONETIC_SECOND_NAME,
                    DataColumn.PHONETIC_LAST_NAME, DataColumn.PHONETIC_NAME_STYLE, DataColumn.RAW_CONTACT_ID,
                    DataColumn.MIME_TYPE, DataColumn.IS_FAVORITE, DataColumn.PHONETIC_DISPLAY_NAME,
                    DataColumn.PINYIN, DataColumn.LANGUAGE_TYPE, DataColumn.SECONDARY_DISPLAY_NAME,
                    DataColumn.INDEX_NAME, DataColumn.DATA15, DataColumn.IS_SHORTCUT};
                queryToGetContactsData = String.format(QUERY_SELECT_CONTACTS_DATA_IN_APAC_MARKET,
                        TextUtils.join(PhoneServiceConstants.CONTACTS_DELIMITER, selectionCols),
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.RAW_CONTACT_ID,
                        TextUtils.join(PhoneServiceConstants.CONTACTS_DELIMITER, contactIdList),
                        DataColumn.MIME_TYPE);
            } else {
                selectionCols = new String[]{DataColumn.DATA1, DataColumn.DATA2, DataColumn.DATA3, DataColumn.DATA5,
                    DataColumn.RAW_CONTACT_ID,
                    DataColumn.MIME_TYPE, DataColumn.IS_FAVORITE, DataColumn.DATA15, DataColumn.IS_SHORTCUT};

                // CACDF-30142 : OP-1161 - [HMI] - Phonebook contacts is not in alphabetic order
                // contact list is sorted considering language specific characters also.
                queryToGetContactsData = String.format(QUERY_SELECT_CONTACTS_DATA,
                        TextUtils.join(PhoneServiceConstants.CONTACTS_DELIMITER, selectionCols),
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.RAW_CONTACT_ID,
                        TextUtils.join(PhoneServiceConstants.CONTACTS_DELIMITER, contactIdList),
                        DataColumn.MIME_TYPE,
                        DataColumn.DATA1);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Query_GEC " + queryToGetContactsData);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Query_MKT " + marketArea);
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                Cursor cursor = db.rawQuery(queryToGetContactsData, null);
                try {
                    if ((cursor != null) && !cursor.isClosed()) {
                        if (cursor.moveToFirst()) {
                            int position = PhoneServiceConstants.COUNT_ZERO;
                            do {
                                int contactId = cursor.getInt(cursor.getColumnIndex(DataColumn.RAW_CONTACT_ID));
                                if (contactDataMap.get(contactId) == null) {
                                    entry = new ContactEntry();
                                    contactDataMap.put(contactId, entry);
                                    mListPositionMap.put(contactId, position);
                                    position++;
                                } else {
                                    entry = contactDataMap.get(contactId);
                                }
                                entry.setContactId(contactId);
                                entry.setListPosition(position);
                                String mimeType = cursor.getString(cursor.getColumnIndex(DataColumn.MIME_TYPE));
                                switch (mimeType) {
                                    case PhoneServiceConstants.MimeType.NAME:
                                        processMimeTypeName(entry, cursor);
                                        break;
                                    case PhoneServiceConstants.MimeType.NUMBER:
                                        processMimeTypeNumber(entry, cursor);
                                        break;
                                    case PhoneServiceConstants.MimeType.PHOTO:
                                        processMimeTypePhoto(entry, cursor);
                                        break;
                                    default:
                                        break;
                                }
                                contactMap.put(contactId, entry);
                            } while (cursor.moveToNext());
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCLFI_CRSR_MOVE_TO_NEXT);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor is null");
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCLFI_SRCH_CRSR_NULL);
                    }
                } catch (SQLException sqlException) {
                    TraceLog.exceptionLog(PhoneServiceConstants.TAG + " exception : ", sqlException);
                    sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDH_GCLFI_EXCEPTION,
                            sqlException.getMessage());
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
                entryList.addAll(contactMap.values());
                ContactsSortingManager contactsSortingManager = ContactsSortingManager.getInstance();
                contactsSortingManager.init(marketArea, countryCode);
                if (marketArea == MARKET_TYPE_APAC) {
                    // To sort contacts according to different countries in APAC market.
                    contactsSortingManager.sortContactList(entryList);
                    updateContactListPosition(entryList);
                }
                contactsSortingManager.sortContactNumbersByType(entryList);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Existing Contact List size : "
                        + entryList.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Existing Contact List : "
                        + entryList);

                sLoggerInstance.info(PhoneServiceLogIds
                                .PHONE_SERVICE_CONTACT_DB_HELPER_GET_CONTACT_LIST_FROM_ID_LIST_SIZE,
                        entryList.size());
            }
        }
        TraceLog.exitLog();
        return entryList;
    }

    /**
     * @brief Function used to update the contact list position after sorting.
     * @param entryList : Contact entry list.
     */
    private void updateContactListPosition(ArrayList<ContactEntry> entryList) {
        TraceLog.entryLog();
        sLoggerInstance.info(PhoneServiceLogIds.CONTACTS_DB_HELPER_UPDATE_CONTACT_LIST_POSITION);
        int index = PhoneServiceConstants.DEFAULT_INDEX_ZERO;
        for (ContactEntry entry : entryList) {
            mListPositionMap.put(entry.getContactId(), index);
            index++;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to process contact name
     * @param entry  : Instance of ContactEntry
     * @param cursor : Cursor from DB
     */
    private void processMimeTypeName(ContactEntry entry, Cursor cursor) {
        ContactName name = new ContactName();
        name.setDisplayName(cursor.getString(cursor.getColumnIndex(DataColumn.DATA1)));
        name.setGivenName(cursor.getString(cursor.getColumnIndex(DataColumn.DATA2)));
        name.setFamilyName(cursor.getString(cursor.getColumnIndex(DataColumn.DATA3)));
        name.setMiddleName(cursor.getString(cursor.getColumnIndex(DataColumn.DATA5)));
        if (sMarketArea == MARKET_TYPE_APAC) {
            name.setPhoneticGivenName(cursor.getString(cursor.getColumnIndex(DataColumn.PHONETIC_FIRST_NAME)));
            name.setPhoneticMiddleName(cursor.getString(cursor.getColumnIndex(DataColumn.PHONETIC_SECOND_NAME)));
            name.setPhoneticFamilyName(cursor.getString(cursor.getColumnIndex(DataColumn.PHONETIC_LAST_NAME)));
            name.setPhoneticNameStyle(cursor.getInt(cursor.getColumnIndex(DataColumn.PHONETIC_NAME_STYLE)));
            name.setPhoneticDisplayName(cursor.getString(cursor.getColumnIndex(
                    DataColumn.PHONETIC_DISPLAY_NAME)));
            name.setPinyinName(cursor.getString(cursor.getColumnIndex(DataColumn.PINYIN)));
            name.setSecondaryName(cursor.getString(cursor.getColumnIndex(DataColumn.SECONDARY_DISPLAY_NAME)));
            name.setLanguageType(cursor.getInt(cursor.getColumnIndex(DataColumn.LANGUAGE_TYPE)));
            String indexName = cursor.getString(cursor.getColumnIndex(DataColumn.INDEX_NAME));
            entry.setIndexName(indexName == null ? PhoneServiceConstants.EMPTY_STRING
                    : indexName.trim().toUpperCase(Locale.getDefault()));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Name_INX " + indexName);
        }
        entry.setContactName(name);
    }

    /**
     * @brief Function used to process contact number
     * @param entry  : Instance of ContactEntry
     * @param cursor : Cursor from DB
     */
    private void processMimeTypeNumber(ContactEntry entry, Cursor cursor) {
        ContactNumber number = new ContactNumber();
        number.setNumber(cursor.getString(cursor.getColumnIndex(DataColumn.DATA1)));
        number.setType(cursor.getInt(cursor.getColumnIndex(DataColumn.DATA2)));
        number.setFavorite(cursor.getInt(cursor.getColumnIndex(DataColumn.IS_FAVORITE))
                == PhoneServiceConstants.COUNT_ONE);
        number.setShortcut(cursor.getInt(cursor.getColumnIndex(DataColumn.IS_SHORTCUT))
                == PhoneServiceConstants.COUNT_ONE);
        entry.addContactNumber(number);
    }

    /**
     * @brief Function used to process contact image
     * @param entry  : Instance of ContactEntry
     * @param cursor : Cursor from DB
     */
    private void processMimeTypePhoto(ContactEntry entry, Cursor cursor) {
        entry.setContactImage(cursor.getBlob(cursor.getColumnIndex(DataColumn.DATA15)));
    }

    /**
     * @brief Function used to remove deleted contacts from database
     * @param deviceId         : Device address
     * @param contactsToDelete : List of contacts hashcode to delete
     */
    public void removeDeletedContacts(String deviceId, List<Integer> contactsToDelete) {
        TraceLog.entryLog();

        if (contactsToDelete != null && !contactsToDelete.isEmpty()
                && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            SQLiteDatabase db = getSqLiteDbInstance();

            String contactsDeleteCondition = String.format(SELECTION_CLAUSE_TO_DELETE_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE,
                    TextUtils.join(",", contactsToDelete),
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    deviceId);

            if (db != null && db.isOpen()) {
                int rowsDeleted = db.delete(PhoneServiceConstants.TableName.RAW_CONTACTS,
                        contactsDeleteCondition,
                        null);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "ContactsDbHelper_removeDeletedContacts()_No of rows deleted : " + rowsDeleted);
                sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_REM_DEL_CONTACTS_DELETED_ROWS,
                        rowsDeleted);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "db is closed or db instance is null ");
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_REMOVE_DELETED_CONTACT_DB_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check account availability from device address
     * @param accountName : Indicates device address
     * @return boolean : Return true if account entry already available
     */
    public boolean checkAccountExistance(String accountName) {
        TraceLog.entryLog();
        boolean accountAvailability = false;
        if (accountName != null && isTableExists(PhoneServiceConstants.TableName.ACCOUNTS)) {
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_CHK_ACC_EXIST_ACCOUNT_NAME,
                    accountName);
            String queryToGetAccountId = String.format(QUERY_SELECT_ACCOUNT_ID,
                    PhoneServiceConstants.AccountsColumn.ID,
                    PhoneServiceConstants.TableName.ACCOUNTS,
                    PhoneServiceConstants.AccountsColumn.ACCOUNT_NAME,
                    accountName);
            SQLiteDatabase database = getSqLiteDbInstance();
            if (database != null && database.isOpen()) {
                Cursor cursor = database.rawQuery(queryToGetAccountId, null);
                try {
                    if (cursor != null && !cursor.isClosed()) {
                        if (cursor.moveToFirst()
                                && cursor.getCount() > PhoneServiceConstants.DEFAULT_INDEX_ZERO) {
                            accountAvailability = true;
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds.CDH_CAE_CRSR_MOVE_TO_NEXT);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor is null");
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_CAE_SRCH_CRSR_NULL);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
                sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_CHK_ACC_EXIST_ACC_AVAILABILITY,
                        accountAvailability);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Account availability for "
                        + accountName + " : " + accountAvailability);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_CAE_ACCOUNT_NAME_NULL);
        }
        TraceLog.exitLog();
        return accountAvailability;
    }

    /**
     * @brief Function used to add account to the table
     * @param accountName : Device address
     */
    public void addAccount(String accountName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Account Name : " + accountName);
        try {
            if (accountName != null) {
                sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_ADD_ACCOUNT_ACCOUNT_NAME,
                        accountName);
                SQLiteDatabase db = getSqLiteDbInstance();
                if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.ACCOUNTS)) {
                    ContentValues values = new ContentValues();
                    values.put(PhoneServiceConstants.AccountsColumn.ACCOUNT_NAME, accountName);
                    values.put(PhoneServiceConstants.AccountsColumn.ACCOUNT_TYPE,
                            PhoneServiceConstants.PACKAGE_PBAPSINK);
                    db.insert(PhoneServiceConstants.TableName.ACCOUNTS, null, values);
                } else {
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_ADD_CONTACT_CONTACT_DB_NULL);
                }

            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_AA_ACCOUNT_NAME_NULL);
            }
        } catch (SQLiteException sqliteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG + " addAccount ", sqliteException);
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_AA_EXCEPTION,
                    sqliteException.getMessage());
            resetDbInstanceOnException();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove account information from Accounts table
     * @param accountName : Device address
     */
    public void removeAccount(String accountName) {
        TraceLog.entryLog();
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.ACCOUNTS)) {
            int rowsDeleted = db.delete(PhoneServiceConstants.TableName.ACCOUNTS,
                    PhoneServiceConstants.AccountsColumn.ACCOUNT_NAME + "='" + accountName + "'",
                    null);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "ContactsDpHelper_removeAccount()_No of rows deleted : " + rowsDeleted);
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_REMOVE_ACCOUNT_ROWS_DELETED,
                    rowsDeleted);
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_REMOVE_CONTACT_CONTACT_DB_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check cached contact availability
     * @param accountName : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    public boolean checkCachedContactAvailability(String accountName) {
        TraceLog.entryLog();
        boolean status = false;
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String queryToGetContactsId = String.format(QUERY_SELECT_CONTACTS_IDS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    accountName);
            Cursor cursor = db.rawQuery(queryToGetContactsId, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.moveToFirst() && cursor.getCount()
                            > PhoneServiceConstants.DEFAULT_INDEX_ZERO) {
                        status = true;
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_CCCA_CRSR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_CCCA_SRCH_CRSR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_CHECK_CACHED_AVAIL_CONTACT_CONTACT_DB_NULL);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Cached contact availability status"
                + status);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_CHECK_CACHED_CONTACT_AVAILABILITY,
                status);

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get SQLiteDatabase instance.
     * @return SQLiteDatabase: instance of SQLiteDatabase.
     */
    public synchronized SQLiteDatabase getSqLiteDbInstance() {
        if (sSqLiteDatabase == null) {
            try {
                sSqLiteDatabase = this.getWritableDatabase();
            } catch (SQLiteException sqliteException) {
                TraceLog.exceptionLog("getSqLiteDbInstance ", sqliteException);
                sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_GSDBI_EXCEPTION,
                        sqliteException.getMessage());
                //resetting sqlite db instance if created instance throws an exception
                sSqLiteDatabase = this.getWritableDatabase();
            }
        }
        return sSqLiteDatabase;
    }

    /**
     * @brief Method to insert favorite contact data into Favorite contacts table.
     * @param favoriteContactData : Instance of FavoriteContactData.
     * @return List&lt;FavoriteContactData&gt; : favorite list after adding the new favorite.
     */
    public List<FavoriteContactData> insertFavoriteContactToTable(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        try {
            if (favoriteContactData != null) {
                SQLiteDatabase db = getSqLiteDbInstance();
                if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.DATA)) {
                    String queryCheck;
                    if (favoriteContactData.isShortCut()) {
                        queryCheck = String.format(QUERY_UPDATE_FAVORITE_VALUE,
                                PhoneServiceConstants.TableName.DATA,
                                DataColumn.IS_SHORTCUT,
                                favoriteContactData.isShortCut()
                                        ? PhoneServiceConstants.INDEX_ONE
                                        : PhoneServiceConstants.DEFAULT_INDEX_ZERO,
                                DataColumn.SHORTCUT_ID,
                                favoriteContactData.getShortcutId(),
                                DataColumn.RAW_CONTACT_ID,
                                favoriteContactData.getContactId(), DataColumn.DATA1,
                                favoriteContactData.getContactNumber(), DataColumn.DATA2,
                                favoriteContactData.getContactType());
                    } else {
                        queryCheck = String.format(QUERY_UPDATE_FAVORITE_VALUE,
                                PhoneServiceConstants.TableName.DATA,
                                DataColumn.IS_FAVORITE, PhoneServiceConstants.INDEX_ONE,
                                DataColumn.FAVORITE_POSITION,
                                favoriteContactData.getPosition(),
                                DataColumn.RAW_CONTACT_ID,
                                favoriteContactData.getContactId(), DataColumn.DATA1,
                                favoriteContactData.getContactNumber(), DataColumn.DATA2,
                                favoriteContactData.getContactType());
                    }
                    db.execSQL(queryCheck);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "insertFavoriteContactToTable query: " + queryCheck);
                    sLoggerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_DB_HELPER_FAV_CONTACT_ENTIRE,
                            favoriteContactData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                    .PS_FAVORITE_CONTACT_DB_HELPER_FAV_PRSNL_DATA,
                            favoriteContactData.favPersonalData(), Log.INFO);
                    favoriteContactDataList = getFavoriteContactsFromTable(
                            favoriteContactData.getDeviceId(), favoriteContactData.getProfileId(),
                            favoriteContactData.isShortCut());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "insertFavoriteContactToTable result: " + favoriteContactDataList.toString());
                    sLoggerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_DB_HELPER_FAV_CONTACT_LIST_SIZE,
                            favoriteContactDataList.size());
                }
            } else {
                favoriteContactDataList = null;
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_IFCTT_FAV_CNTCT_DATA_NULL);
            }
        } catch (SQLiteException sqliteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG + " insertFavoriteContactToTable ",
                    sqliteException);
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_UCI_EXCEPTION,
                    sqliteException.getMessage());
            resetDbInstanceOnException();
        }

        TraceLog.exitLog();
        return favoriteContactDataList;
    }

    /**
     * @brief Method to get favorite contacts count for a device.
     * @param deviceId  : Device id .
     * @param profileId : User profile id.
     * @return int : Count of favorite contacts.
     */
    public int getFavoriteContactsCount(String deviceId, String profileId) {
        TraceLog.entryLog();
        List<FavoriteContactData> favorites = getFavoriteContactsFromTable(deviceId, profileId, false);
        TraceLog.exitLog();
        return favorites.size();
    }

    /**
     * @brief Method to remove an already added contact.
     * @param favoriteContactData :  Instance of FavoriteContactData.
     * @return List&lt;FavoriteContactData&gt; : Updated list of favorite contacts.
     */
    @Nullable
    public List<FavoriteContactData> removeFavoriteContactFromTable(FavoriteContactData favoriteContactData) {
        List<FavoriteContactData> favoriteContactDataList;
        if (favoriteContactData != null && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                int listPosition = favoriteContactData.getPosition();
                //CACDF-104712 : selecting fav item position from db to avoid fav
                // list position shuffle while re-arranging the list after deleting a item
                String querySelectFavPosition = String.format(QUERY_SELECT_FAVORITR_POSITION_BY_ID,
                        DataColumn.FAVORITE_POSITION,
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.RAW_CONTACT_ID, favoriteContactData.getContactId(),
                        DataColumn.MIME_TYPE, PhoneServiceConstants.MimeType.NUMBER,
                        DataColumn.DATA1, favoriteContactData.getContactNumber(),
                        DataColumn.DATA2, favoriteContactData.getContactType(),
                        DataColumn.IS_FAVORITE, PhoneServiceConstants.DEFAULT_VALUE_ONE);
                Cursor cursor = db.rawQuery(querySelectFavPosition, null);
                try {
                    if ((cursor != null) && !cursor.isClosed() && cursor.moveToFirst()) {
                        listPosition = cursor.getInt(cursor.getColumnIndex(
                                DataColumn.FAVORITE_POSITION));
                        sLoggerInstance
                                .info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_ITEM_POSITION,
                                        listPosition);
                    } else {
                        sLoggerInstance
                                .info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_ITEM_COURSOR_NULL,
                                        listPosition);
                    }
                } catch (SQLiteException e) {
                    sLoggerInstance
                            .info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_ITEM_SQLITE_EXCEPTION,
                                    e.getMessage());
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
                String queryCheck = String.format(QUERY_UPDATE_FAVORITE_CONTACT_VALUE,
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.IS_FAVORITE,
                        PhoneServiceConstants.DEFAULT_INDEX_ZERO,
                        DataColumn.FAVORITE_POSITION,
                        null,
                        DataColumn.RAW_CONTACT_ID, favoriteContactData.getContactId(),
                        DataColumn.DATA1, favoriteContactData.getContactNumber(),
                        DataColumn.DATA2, favoriteContactData.getContactType());
                db.execSQL(queryCheck);
                //updating fav item position after removing one item
                updateListPositionInTable(listPosition);
                String deviceId = favoriteContactData.getDeviceId();
                String profileId = favoriteContactData.getProfileId();
                favoriteContactDataList = getFavoriteContactsFromTable(deviceId,
                        profileId, false);
                sLoggerInstance
                        .info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_CONTACT_FROM_TABLE_DEL_STATUS,
                                true);
            } else {
                favoriteContactDataList = null;
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_RFCFT_DB_INSTANCE_NULL);
            }
        } else {
            favoriteContactDataList = null;
            sLoggerInstance
                    .info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_CONTACT_FAVORITE_CONTACT_DATA_NULL);
        }

        return favoriteContactDataList;
    }

    /**
     * @brief Method to remove a shortcut contact.
     * @param shortcutId : Unique shortcut id.
     */
    public void removeShortcutContactFromTable(String shortcutId) {
        TraceLog.entryLog();
        if (shortcutId != null && isTableExists(PhoneServiceConstants.TableName.DATA)) {

            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                String queryCheck = String.format(QUERY_UPDATE_SHORTCUT_CONTACT_VALUE,
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.IS_SHORTCUT,
                        PhoneServiceConstants.DEFAULT_INDEX_ZERO,
                        DataColumn.SHORTCUT_ID, null,
                        DataColumn.SHORTCUT_ID, shortcutId);
                db.execSQL(queryCheck);
                sLoggerInstance.info(PhoneServiceLogIds
                                .PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_CONTACT_FROM_TABLE_DEL_STATUS,
                        true);
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_RSFCFT_DB_INSTANCE_NULL);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_RSFCFT_SHORTCUT_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to remove all shortcuts from db.
     */
    public void removeAllShortcuts() {
        TraceLog.entryLog();
        if (isTableExists(PhoneServiceConstants.TableName.DATA)) {

            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                String shortcutUpdateQuery = String.format(QUERY_UPDATE_SHORTCUT_CONTACT_VALUE,
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.IS_SHORTCUT,
                        PhoneServiceConstants.DEFAULT_INDEX_ZERO,
                        DataColumn.SHORTCUT_ID, null,
                        DataColumn.IS_SHORTCUT, PhoneServiceConstants.DEFAULT_VALUE_ONE);
                db.execSQL(shortcutUpdateQuery);
                sLoggerInstance.info(PhoneServiceLogIds
                                .PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_CONTACT_FROM_TABLE_DEL_STATUS,
                        true);
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_RSFCFT_DB_INSTANCE_NULL);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_RSFCFT_SHORTCUT_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @param deviceId : Represents corresponding device id
     * @param contactId : Represents corresponding contact id
     * @return boolean : return true if specific contact is available
     */
    public boolean isValidShortcut(String deviceId, int contactId) {
        TraceLog.entryLog();
        boolean isValid = false;
        ArrayList<Integer> contactIds = new ArrayList<>();
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)
                && (isTableExists(PhoneServiceConstants.TableName.DATA))) {
            String queryToGetContactIdList = String.format(QUERY_SELECT_FAVORITE_CONTACTS_IDS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    deviceId, DataColumn.RAW_CONTACT_ID,
                    contactId);
            Cursor cursor = db.rawQuery(queryToGetContactIdList, null);
            try {
                if ((cursor != null) && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            int id = cursor.getInt(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID));
                            if (id != PhoneServiceConstants.DEFAULT_VALUE) {
                                contactIds.add(id);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_DB_NULL);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contact list size : "
                + contactIds.size());
        TraceLog.exitLog();
        if (contactIds.contains(contactId)) {
            //for contact ids that contains corresponding contact id of Shortcut data
            isValid = true;
        }
        return isValid;
    }

    /**
     * @brief Method to update list position in Table after deleting an item.
     * @param listPosition : position of deleted item.
     */
    private void updateListPositionInTable(int listPosition) {
        TraceLog.entryLog();
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            String query = String.format(QUERY_UPDATE_FAVORITE_LIST_POSITION_ON_DELETION,
                    PhoneServiceConstants.TableName.DATA,
                    DataColumn.FAVORITE_POSITION,
                    DataColumn.FAVORITE_POSITION,
                    DataColumn.FAVORITE_POSITION,
                    listPosition);
            db.execSQL(query);
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_ULPIT_DB_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the favorite contacts from table.
     * @param deviceId  : Device id .
     * @param profileId : User profile id.
     * @return List&lt;FavoriteContactData&gt; :  List of favorite contacts.
     */
    public synchronized List<FavoriteContactData> getFavoriteContactsFromTable(String deviceId,
                                                                  String profileId, boolean isShortcut) {
        TraceLog.entryLog();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        SQLiteDatabase db = getSqLiteDbInstance();
        String queryCheck;
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.DATA)
                && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String[] selectionColumns = {DataColumn.RAW_CONTACT_ID,
                PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                DataColumn.DATA1, DataColumn.DATA2, DataColumn.FAVORITE_POSITION, DataColumn.IS_SHORTCUT,
                DataColumn.SHORTCUT_ID};
            if (isShortcut) {
                queryCheck = String.format(QUERY_SELECT_SHORTCUT_CONTACTS,
                        TextUtils.join(",", selectionColumns),
                        PhoneServiceConstants.TableName.DATA,
                        PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                        DataColumn.RAW_CONTACT_ID,
                        DataColumn.IS_SHORTCUT,
                        PhoneServiceConstants.INDEX_ONE,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                        deviceId,
                        DataColumn.FAVORITE_POSITION);
            } else {
                queryCheck = String.format(QUERY_SELECT_FAVORITE_CONTACTS,
                        TextUtils.join(",", selectionColumns),
                        PhoneServiceConstants.TableName.DATA,
                        PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                        DataColumn.RAW_CONTACT_ID,
                        DataColumn.IS_FAVORITE,
                        PhoneServiceConstants.INDEX_ONE,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                        deviceId,
                        DataColumn.FAVORITE_POSITION);
            }
            Cursor cursor = db.rawQuery(queryCheck, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.moveToFirst()
                            && cursor.getCount() > PhoneServiceConstants.COUNT_ZERO) {

                        do {
                            FavoriteContactData favoriteContactData = new FavoriteContactData();
                            int contactId = cursor.getInt(cursor.getColumnIndex(
                                    DataColumn.RAW_CONTACT_ID));
                            favoriteContactData.setContactId(contactId);
                            String name = cursor.getString(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.GIVEN_NAME));
                            String family = cursor.getString(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.FAMILY_NAME));
                            String displayName = PhoneServiceUtilities.getContactNameForRegion(
                                    sMarketArea, name, family);
                            favoriteContactData.setDisplayName(displayName);
                            favoriteContactData.setFirstName(name);
                            favoriteContactData.setLastName(family);
                            favoriteContactData.setContactNumber(cursor.getString(cursor
                                    .getColumnIndex(DataColumn.DATA1)));
                            favoriteContactData.setContactType(cursor.getInt(cursor
                                    .getColumnIndex(DataColumn.DATA2)));
                            favoriteContactData.setPosition(cursor.getInt(cursor
                                    .getColumnIndex(DataColumn.FAVORITE_POSITION)));
                            favoriteContactData.setIsShortCut(cursor.getInt(cursor.getColumnIndex(
                                    DataColumn.IS_SHORTCUT))
                                    == PhoneServiceConstants.COUNT_ONE);
                            favoriteContactData.setShortcutId(cursor.getString(cursor
                                    .getColumnIndex(DataColumn.SHORTCUT_ID)));
                            favoriteContactData.setDeviceId(deviceId);
                            favoriteContactData.setProfileId(profileId);
                            favoriteContactDataList.add(favoriteContactData);
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GFCFT_CRSR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_GFCFT_SRCH_CRSR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "updateFavoriteContactToTable query: " + queryCheck + " favlist: "
                            + favoriteContactDataList.toString());
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GFCFT_DB_INSTANCE_NULL);
        }

        TraceLog.exitLog();
        return favoriteContactDataList;
    }


    /**
     * @brief Method to fetch the shortcut contacts from table.
     * @param shortcutId : Hashcode of shortcut contact
     * @return FavoriteContactData :  Shortcut data.
     */
    @Nullable
    public FavoriteContactData getShortcutFromTable(String shortcutId) {
        TraceLog.entryLog();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        if (shortcutId != null
                && isTableExists(PhoneServiceConstants.TableName.DATA)
                && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            SQLiteDatabase db = getSqLiteDbInstance();
            String[] selectionColumns = {DataColumn.RAW_CONTACT_ID,
                PhoneServiceConstants.RawContactsColumn.GIVEN_NAME,
                PhoneServiceConstants.RawContactsColumn.FAMILY_NAME,
                DataColumn.DATA1, DataColumn.DATA2, DataColumn.FAVORITE_POSITION, DataColumn.IS_SHORTCUT,
                DataColumn.SHORTCUT_ID, PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME};
            String queryCheck = String.format(QUERY_SELECT_SHORTCUT_CONTACT_FOR_HASHCODE,
                    TextUtils.join(",", selectionColumns),
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    DataColumn.SHORTCUT_ID,
                    shortcutId);

            if (db != null && db.isOpen()) {
                Cursor cursor = db.rawQuery(queryCheck, null);
                try {
                    if (cursor != null && !cursor.isClosed()) {
                        if (cursor.moveToFirst()
                                && cursor.getCount() > PhoneServiceConstants.COUNT_ZERO) {
                            do {
                                int contactId = cursor.getInt(cursor.getColumnIndex(
                                        DataColumn.RAW_CONTACT_ID));
                                favoriteContactData.setContactId(contactId);
                                String name = cursor.getString(cursor.getColumnIndex(
                                        PhoneServiceConstants.RawContactsColumn.GIVEN_NAME));
                                String family = cursor.getString(cursor.getColumnIndex(
                                        PhoneServiceConstants.RawContactsColumn.FAMILY_NAME));
                                String displayName = PhoneServiceUtilities.getContactNameForRegion(
                                        sMarketArea, name, family);
                                favoriteContactData.setDisplayName(displayName);
                                favoriteContactData.setFirstName(name);
                                favoriteContactData.setLastName(family);
                                favoriteContactData.setContactNumber(cursor.getString(cursor
                                        .getColumnIndex(DataColumn.DATA1)));
                                favoriteContactData.setContactType(cursor.getInt(cursor
                                        .getColumnIndex(DataColumn.DATA2)));
                                favoriteContactData.setPosition(cursor.getInt(cursor
                                        .getColumnIndex(DataColumn.FAVORITE_POSITION)));
                                favoriteContactData.setIsShortCut(cursor.getInt(cursor.getColumnIndex(
                                        DataColumn.IS_SHORTCUT))
                                        == PhoneServiceConstants.COUNT_ONE);
                                favoriteContactData.setShortcutId(cursor.getString(cursor
                                        .getColumnIndex(DataColumn.SHORTCUT_ID)));
                                favoriteContactData.setDeviceId(cursor.getString(cursor
                                        .getColumnIndex(PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME)));
                                favoriteContactData.setProfileId(PhoneServiceConstants.DEFAULT_PROFILE_ID);
                            } while (cursor.moveToNext());
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSFT_CRSR_MOVE_TO_NEXT);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor is null");
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSFT_SRCH_CRSR_NULL);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " TotalFavorites "
                        + favoriteContactData);
                if (favoriteContactData.toString() != null) {
                    sLoggerInstance.info(PhoneServiceLogIds
                            .PS_CONTACT_DB_HELPER_GET_SHORTCUT_FROM_TABLE_FAV_CONTACT,
                            favoriteContactData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                    .PS_CDH_GET_SHORTCUT_FRM_TABLE_FAV_CONTACT_PRSNL_DATA,
                            favoriteContactData.favPersonalData(), Log.INFO);
                } else {
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSFT_FAV_CONTACT_DATA_NULL);
                }
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSFT_SHORTCUT_ID_NULL);
            }
        }
        TraceLog.exitLog();
        return favoriteContactData;
    }

    /**
     * @brief Function used to get list of contact IDs available for a device
     * @param deviceId : Device address
     * @return List&lt;Integer&gt; : List of available contact id
     */
    private List<Integer> getContactIdListForDevice(String deviceId) {
        TraceLog.entryLog();
        ArrayList<Integer> contactIdList = new ArrayList<>();

        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String queryToGetContactIdList = String.format(QUERY_SELECT_CONTACTS_IDS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    deviceId);

            Cursor cursor = db.rawQuery(queryToGetContactIdList, null);
            try {
                if ((cursor != null) && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            int contactId = cursor.getInt(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID));
                            if (contactId != PhoneServiceConstants.DEFAULT_VALUE) {
                                contactIdList.add(contactId);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCILFD_CRSR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCILFD_SRCH_CRSR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCILFD_DB_NULL);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contact list size : "
                + contactIdList.size());

        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_CONTACT_ID_LIST_FOR_DEVICE_LIST_SIZE,
                contactIdList.size());
        TraceLog.exitLog();
        return contactIdList;
    }

    /**
     * @brief Function used to get list of contact IDs of favorites available for a device
     * @param deviceId : Device address
     * @return List&lt;Integer&gt; : List of available contact id
     */
    private List<Integer> getFavoriteContactIdListForDevice(String deviceId) {
        TraceLog.entryLog();
        ArrayList<Integer> favoriteContactIdList = new ArrayList<>();
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String queryToGetContactIdList = String.format(QUERY_SELECT_FAVORITE_CONTACTS_IDS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.TableName.DATA,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    DataColumn.RAW_CONTACT_ID,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    deviceId, DataColumn.IS_FAVORITE,
                    PhoneServiceConstants.INDEX_ONE);
            Cursor cursor = db.rawQuery(queryToGetContactIdList, null);
            try {
                if ((cursor != null) && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            int contactId = cursor.getInt(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID));
                            if (contactId != PhoneServiceConstants.DEFAULT_VALUE) {
                                favoriteContactIdList.add(contactId);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_DB_NULL);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contact list size : "
                + favoriteContactIdList.size());

        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_LIST_SIZE,
                favoriteContactIdList.size());
        TraceLog.exitLog();
        return favoriteContactIdList;
    }

    /**
     * @brief Function used to get list of contact IDs from list of hashcode
     * @param deviceId : Device address
     * @param contactHashcodeList : list of contact hashcode to delete
     * @return List&lt;Integer&gt; : List of available contact id
     */
    public ArrayList<Integer> getContactIdListFromHashcode(String deviceId, List<Integer> contactHashcodeList) {
        TraceLog.entryLog();
        ArrayList<Integer> contactIdList = new ArrayList<>();
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String queryToGetContactIdList = String.format(QUERY_SELECT_CONTACTS_IDS_FOR_HASHCODE,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE,
                    TextUtils.join(PhoneServiceConstants.RECENT_COMMA, contactHashcodeList),
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    deviceId);
            Cursor cursor = db.rawQuery(queryToGetContactIdList, null);
            try {
                if ((cursor != null) && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            int contactId = cursor.getInt(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID));
                            if (contactId != PhoneServiceConstants.DEFAULT_VALUE) {
                                contactIdList.add(contactId);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_HASHCODE_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_HASHCODE_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_HASHCODE_DB_NULL);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Contact id list size : "
                + contactIdList.size());
        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_CONTACT_ID_LIST_FOR_HASH_CODE,
                contactIdList.size());
        TraceLog.exitLog();
        return contactIdList;
    }

    /**
     * @brief Function used to get the contacts count for a device
     * @param deviceId : Device address
     * @return int : contact count
     */
    public int getContactListCountForDevice(String deviceId) {
        int totalContactsCount = PhoneServiceConstants.DEFAULT_DEVICE_INDEX;
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String queryToGetContactIdList = String.format(QUERY_SELECT_CONTACTS_IDS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                    deviceId);
            Cursor cursor = db.rawQuery(queryToGetContactIdList, null);
            try {
                if ((cursor != null) && (!cursor.isClosed()) && (cursor.moveToFirst())) {

                    totalContactsCount = cursor.getCount();

                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GET_CONTACT_LIST_COUNT_DB_NULL);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "totalContactsCount"
                + totalContactsCount);
        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_CONTACT_COUNT_FOR_DEVICE,
                totalContactsCount);
        return totalContactsCount;
    }

    /**
     * @brief Function used to delete rows from Data table
     * @param contactIdList : List of raw contact id
     */
    public void removeContactsFromData(List<Integer> contactIdList) {
        TraceLog.entryLog();
        if (contactIdList != null && !contactIdList.isEmpty()
                && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_HELPER_REMOVE_CONTACTS_FROM_DATA_PARAM_SIZE,
                    contactIdList.size());
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                String contactsDeleteCondition = String.format(
                        SELECTION_CLAUSE_TO_DELETE_CONTACTS_DATA,
                        DataColumn.RAW_CONTACT_ID,
                        TextUtils.join(",", contactIdList));
                int rowsDeleted = db.delete(PhoneServiceConstants.TableName.DATA,
                        contactsDeleteCondition,
                        null);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "ContactsDbHelper_removeContactsFromData()_No of rows deleted : " + rowsDeleted);
                sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_DEL_CONTACT_DATA_ROWS_DELETED,
                        rowsDeleted);
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_HELPER_REMOVE_CONTACTS_FROM_DATA_DB_NULL);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_HELPER_REMOVE_CONTACTS_FROM_DATA_LIST_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get shortcuts to grayout from Data table
     * @param deviceId : Device address
     * @param contactIdList : List of raw contact id
     * @return List&lt;String&gt; : List of available shortcut ids.
     */
    public ArrayList<String> getShortcutListToGreyout(String deviceId, List<Integer> contactIdList) {
        TraceLog.entryLog();
        ArrayList<String> shortcutIdList = new ArrayList<>();
        if (contactIdList != null && !contactIdList.isEmpty()
                && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()) {
                String queryToGetShortcutIdList = String.format(
                        SELECTION_CLAUSE_TO_GET_SHORTCUT_TO_GRAYOUT,
                        DataColumn.SHORTCUT_ID,
                        PhoneServiceConstants.TableName.DATA,
                        PhoneServiceConstants.TableName.RAW_CONTACTS,
                        PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                        deviceId,
                        DataColumn.RAW_CONTACT_ID,
                        TextUtils.join(PhoneServiceConstants.RECENT_COMMA, contactIdList),
                        DataColumn.SHORTCUT_ID);
                Cursor cursor = db.rawQuery(queryToGetShortcutIdList, null);
                try {
                    if ((cursor != null) && !cursor.isClosed()) {
                        if ((cursor.moveToFirst())) {
                            do {
                                String shortcutId = cursor.getString(cursor.getColumnIndex(
                                        DataColumn.SHORTCUT_ID));
                                shortcutIdList.add(shortcutId);
                            } while (cursor.moveToNext());
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds
                                    .PS_CONTACTS_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_CURSOR_MOVE_TO_NEXT);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor is null");
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_CURSOR_NULL);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds
                        .PS_CONTACTS_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_DB_NULL);
            }

        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Shortcut list size : "
                + shortcutIdList.size());

        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_LIST_SIZE,
                shortcutIdList.size());
        TraceLog.exitLog();
        return shortcutIdList;

    }

    /**
     * @brief To get the search list based on search list by number.
     * @param cursor     : Instance of Cursor.
     * @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    private List<ContactEntry> getSearchListByNumber(Cursor cursor) {
        List<ContactEntry> searchList = new ArrayList<>();
        ContactEntry contactEntry;
        ContactName contactName;
        ConcurrentHashMap<Integer, ContactEntry> searchDataMap = new ConcurrentHashMap<>();
        int cursorCount = cursor.getCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "ContactsDbHelper_getSearchByNumber()_cursorCount " + cursorCount);

        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_LIST_BY_NUM_CURSOR_COUNT,
                cursorCount);

        //For keypad search only one exact match need to be taken.
        if (cursorCount == PhoneServiceConstants.COUNT_ONE) {
            int contactId = cursor.getInt(cursor.getColumnIndex(DataColumn.RAW_CONTACT_ID));
            if (searchDataMap.get(contactId) == null) {
                contactEntry = new ContactEntry();
                searchDataMap.put(contactId, contactEntry);
            } else {
                contactEntry = searchDataMap.get(contactId);
            }
            contactName = new ContactName();
            String mimeType = cursor.getString(cursor.getColumnIndex(DataColumn.MIME_TYPE));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "ContactsDbHelper_getSearchListByNumber()_mimeType : " + mimeType);
            if (mimeType != null && mimeType.equals(PhoneServiceConstants.MimeType.NUMBER)) {
                String phoneNumber = cursor.getString(cursor.getColumnIndex(Phone.NUMBER));
                int contactType = cursor.getInt(cursor.getColumnIndex(Phone.TYPE));
                ContactNumber contactNumber = new ContactNumber();
                contactNumber.setNumber(phoneNumber);
                contactNumber.setType(contactType);
                contactEntry.addContactNumber(contactNumber);
                String displayName = cursor.getString(cursor.getColumnIndex(PhoneServiceConstants.RawContactsColumn
                                .DISPLAY_NAME));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "ContactsDbHelper_getSearchListByNumber()_displayName : " + displayName);

                if (displayName != null) {
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                    .PS_CONTACT_DB_HELPER_GET_SEARCH_LIST_BY_NUM_DISP_NAME, displayName, Log.INFO);
                } else {
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSLBN_DSPLY_NAME_NULL_OR_INVALID);
                }
                sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_SEARCH_LIST_BY_NUM_MIME_TYPE,
                        mimeType);

                contactName.setDisplayName(displayName);
                contactEntry.setContactName(contactName);
                searchList.add(contactEntry);
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSLBN_MIME_TYPE_NULL_OR_INVALID);
            }
        }
        return searchList;
    }

    /**
     * @brief To get the list position for contact id.
     * @return int  : contact position in list.
     */
    public int getContactListPosition(int contactId) {
        int contactPosition = PhoneServiceConstants.INVALID_POSITION_OF_RESULT_SET;
        if (mListPositionMap != null && !mListPositionMap.isEmpty()) {
            contactPosition = mListPositionMap.get(contactId);
        }
        return contactPosition;

    }

    /**
     * @brief To get the search list based on search list by number.
     * @param cursor : Instance of Cursor.
     * @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    private List<ContactEntry> getContactDataFromNumber(@NonNull Cursor cursor) {
        List<ContactEntry> searchList = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        ContactName contactName = new ContactName();
        int cursorCount = cursor.getCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "ContactsDbHelper_getContactDataFromNumber()_cursorCount " + cursorCount);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GET_CONTACTDATA_FRM_NUM_CURSOR_COUNT,
                cursorCount);

        if (cursor.moveToFirst()) {

            int contactId = cursor.getInt(cursor.getColumnIndex(DataColumn.RAW_CONTACT_ID));

            String mimeType = cursor.getString(cursor.getColumnIndex(DataColumn.MIME_TYPE));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "ContactsDbHelper_getContactDataFromNumber()_mimeType : " + mimeType);
            if (mimeType != null && mimeType.equals(PhoneServiceConstants.MimeType.NUMBER)) {
                String phoneNumber = cursor.getString(cursor.getColumnIndex(Phone.NUMBER));
                int contactType = cursor.getInt(cursor.getColumnIndex(Phone.TYPE));
                ContactNumber contactNumber = new ContactNumber();
                contactNumber.setNumber(phoneNumber);
                contactNumber.setType(contactType);
                contactNumber.setFavorite(cursor.getInt(cursor.getColumnIndex(DataColumn.IS_FAVORITE))
                        == PhoneServiceConstants.COUNT_ONE);
                contactEntry.addContactNumber(contactNumber);
                String displayName = cursor.getString(cursor
                        .getColumnIndex(PhoneServiceConstants.RawContactsColumn
                                .DISPLAY_NAME));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "ContactsDbHelper_getContactDataFromNumber()_displayName : " + displayName);

                if (displayName != null) {
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CONTACT_DB_HELPER_GET_CONTACTDATA_FRM_NUM_DISP_NAME, displayName, Log.INFO);
                } else {
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCDFN_DSPLY_NAME_NULL_OR_INVALID);
                }
                sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_CONTACTDATA_FRM_NUM_MIME_TYPE,
                        mimeType,
                        "PhoneService ContactsDbHelper getContactDataFromNumber mimeType :" + mimeType);
                String givenName = cursor.getString(cursor
                        .getColumnIndex(PhoneServiceConstants.RawContactsColumn.GIVEN_NAME));
                String familyName = cursor.getString(cursor
                        .getColumnIndex(PhoneServiceConstants.RawContactsColumn.FAMILY_NAME));
                contactName.setDisplayName(displayName);
                contactName.setGivenName(givenName);
                contactName.setFamilyName(familyName);
                contactEntry.setContactName(contactName);
                contactEntry.setContactId(contactId);
                searchList.add(contactEntry);
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_GCDFN_MIME_TYPE_NULL_OR_INVALID);
            }
        }
        return searchList;
    }

    /**
     * @breif Method used to update DB  when favorite list is changed.
     * @param newPosition         : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     * @return List &ltFavoriteContactData &gt : reordered list from DB.
     */
    public List<FavoriteContactData> changeFavoriteContactListPosition(int newPosition,
                                                                       FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        String changePositionList;
        List<FavoriteContactData> favoriteContactDataList;
        if (favoriteContactData != null && isTableExists(PhoneServiceConstants.TableName.DATA)
                && favoriteContactData.getDeviceId() != null && !favoriteContactData.getDeviceId().isEmpty()) {
            int previousPosition = favoriteContactData.getPosition();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Fv preivousposition " + previousPosition
                    + "  new position " + newPosition + "name " + favoriteContactData.getDisplayName());

            sLoggerInstance.info(PhoneServiceLogIds
                            .PHONE_SERVICE_CONTACT_DB_HELPER_CHNGE_FAV_CONTCT_LIST_POS_PREV_NEW_POS,
                    new Integer[]{previousPosition, newPosition},
                    "previousPosition = [" + previousPosition + "], newposition = ["
                            + newPosition + "], ");
            //Inorder to avoid accidental position change of favorites in other connected device,
            // first contacts ids of contacts marked as favorite are obtained for the device and
            // then the position update query is executed on that list
            List<Integer> favoriteContactIds = getFavoriteContactIdListForDevice(favoriteContactData.getDeviceId());
            if (favoriteContactData.getDisplayName() != null) {
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                .PS_CONTACT_DB_HELPER_CHNGE_FAV_CONTCT_LIST_POS_DISP_NAME,
                        favoriteContactData.getDisplayName(), Log.INFO);
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds
                        .PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_CONTACT_NAME_NULL);
            }
            if (!favoriteContactIds.isEmpty()) {
                boolean isUpwards;
                isUpwards = checkDirection(newPosition, previousPosition);
                SQLiteDatabase db = getSqLiteDbInstance();
                if (db != null && db.isOpen()) {
                    db.beginTransaction();
                    if (isUpwards) {
                        changePositionList = String.format(QUERY_UPDATE_FAVORITE_POSITION_DOWNWARDS,
                                PhoneServiceConstants.TableName.DATA,
                                DataColumn.FAVORITE_POSITION,
                                DataColumn.FAVORITE_POSITION,
                                DataColumn.FAVORITE_POSITION,
                                newPosition,
                                DataColumn.FAVORITE_POSITION,
                                previousPosition,
                                DataColumn.RAW_CONTACT_ID,
                                TextUtils.join(PhoneServiceConstants.RECENT_COMMA, favoriteContactIds));
                    } else {
                        changePositionList = String.format(QUERY_UPDATE_FAVORITE_POSITION_UPWARDS,
                                PhoneServiceConstants.TableName.DATA,
                                DataColumn.FAVORITE_POSITION,
                                DataColumn.FAVORITE_POSITION,
                                DataColumn.FAVORITE_POSITION,
                                previousPosition,
                                DataColumn.FAVORITE_POSITION,
                                newPosition,
                                DataColumn.RAW_CONTACT_ID,
                                TextUtils.join(PhoneServiceConstants.RECENT_COMMA, favoriteContactIds));

                    }
                    db.execSQL(changePositionList);
                    String query = String.format(QUERY_UPDATE_FAVORITE_POSITION_TO_POSITION,
                            PhoneServiceConstants.TableName.DATA,
                            DataColumn.FAVORITE_POSITION,
                            newPosition,
                            DataColumn.RAW_CONTACT_ID, favoriteContactData.getContactId(),
                            DataColumn.DATA1, favoriteContactData.getContactNumber(),
                            DataColumn.DATA2, favoriteContactData.getContactType());
                    db.execSQL(query);
                    db.setTransactionSuccessful();
                    db.endTransaction();
                    favoriteContactDataList = getFavoriteContactsFromTable(favoriteContactData.getDeviceId(),
                            favoriteContactData.getProfileId(), false);
                } else {
                    favoriteContactDataList = null;
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DB is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_DB_NULL);
                }
            } else {
                favoriteContactDataList = null;
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "ID List is null");
                sLoggerInstance.warn(PhoneServiceLogIds
                        .PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_ID_LIST_NULL);
            }
        } else {
            favoriteContactDataList = null;
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Favorite contact data is null");
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_DATA_NULL);
        }
        TraceLog.exitLog();
        return favoriteContactDataList;
    }

    /**
     * @brief Method to find the direction in which item is moved.
     * @param newPosition      : new position of item in the list;
     * @param previousPosition : previous position of item in the list.
     * @return boolean : true if item move upwards.
     */
    private boolean checkDirection(int newPosition, int previousPosition) {
        TraceLog.entryLog();
        boolean isUpwards;
        if (newPosition < previousPosition) {
            isUpwards = true;
        } else {
            isUpwards = false;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Is item moved upwards " + isUpwards);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_CHECK_DIRECTION_IS_UPWARDS,
                isUpwards);
        TraceLog.exitLog();
        return isUpwards;
    }

    /**
     * @brief To get the search list based on search list by name.
     * @param cursor     : Instance of Cursor.
     * @param searchText : Represents the search text.
     * @param marketArea : Represents the market area.
     * @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    private List<ContactEntry> getSearchListByName(Cursor cursor, String searchText,
                                                   int marketArea) {
        List<ContactEntry> searchList = new ArrayList<>();
        ContactEntry contactEntry;
        ContactName contactName = null;
        ConcurrentHashMap<Integer, ContactEntry> searchDataMap = new ConcurrentHashMap<>();
        if (cursor != null && !cursor.isClosed() && cursor.moveToFirst()) {
            int cursorCount = cursor.getCount();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "ContactsDbHelper_getSearchListByName()_cursorCount " + cursorCount);
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_HELPER_GET_SRCH_LIST_NAME_CRSR_COUNT,
                    cursorCount);
            do {
                int contactId = cursor.getInt(cursor.getColumnIndex(DataColumn.RAW_CONTACT_ID));
                if (searchDataMap.get(contactId) == null) {
                    contactEntry = new ContactEntry();
                    contactName = new ContactName();
                    searchDataMap.put(contactId, contactEntry);
                } else {
                    contactEntry = searchDataMap.get(contactId);
                }
                contactEntry.setContactId(contactId);
                // CACDF-14946 - if mListPositionMap doesn't contain contactId, it will return null value and may throw
                // null pointer exception while setting null to primitive int variable. Therefore, make sure to set
                // valid int value
                contactEntry.setListPosition(mListPositionMap.get(contactId) != null ? mListPositionMap.get(contactId)
                        : PhoneServiceConstants.DEFAULT_INDEX_ZERO);
                String mimeType = cursor.getString(cursor.getColumnIndex(DataColumn.MIME_TYPE));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "ContactsDbHelper_getSearchListByName()_mimeType : " + mimeType);
                if (mimeType != null && mimeType.equals(PhoneServiceConstants.MimeType.NAME)) {
                    sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_HELPER_GET_SRCH_LIST_BY_NAME_MIME_TYPE,
                            mimeType, "PhoneService ContactsDbHelper getSearchListByName mimeType");
                    String displayName = cursor.getString(cursor
                            .getColumnIndex(PhoneServiceConstants.RawContactsColumn.DISPLAY_NAME));
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "ContactDbHelper_getSearchListByName()_displayName : " + displayName);

                    String givenName = null;
                    String familyName = null;
                    String middleName = null;
                    String normalisedDisplayName = PhoneServiceConstants.EMPTY_STRING;

                    if (displayName != null) {
                        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                .PS_CONTACT_DB_HELPER_GET_SRCH_LIST_BY_NAME_DISP_NAME,
                                "PhoneService ContactsDbHelper getSearchListByName displayName :"
                                        + displayName, Log.INFO);
                        givenName = cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.GIVEN_NAME));
                        familyName = cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.FAMILY_NAME));
                        middleName = cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.MIDDLE_NAME));
                        normalisedDisplayName = cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.NORMALISED_DISPLAY_NAME));
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSLBNM_DSPLY_NAME_NULL_OR_INVALID);
                    }
                    contactName.setDisplayName(displayName);
                    //For LATAM market, contacts should be shown as FirstName then LastName.
                    contactName.setGivenName(givenName);
                    contactName.setFamilyName(familyName);
                    contactName.setMiddleName(middleName);
                    if (marketArea == MARKET_TYPE_APAC) {
                        contactName.setPhoneticGivenName(cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.PHONETIC_GIVEN_NAME)));
                        contactName.setPhoneticMiddleName(cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.PHONETIC_MIDDLE_NAME)));
                        contactName.setPhoneticFamilyName(cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn.PHONETIC_FAMILY_NAME)));
                        contactName.setPhoneticDisplayName(cursor.getString(cursor.getColumnIndex(
                                DataColumn.PHONETIC_DISPLAY_NAME)));
                        contactName.setPinyinName(cursor.getString(cursor.getColumnIndex(DataColumn.PINYIN)));
                        contactName.setSecondaryName(cursor.getString(cursor.getColumnIndex(
                                DataColumn.SECONDARY_DISPLAY_NAME)));
                        //check if the normalisedDisplayName comes under Japaneese/chineese/korean language
                        //then no need to format the name.Other wise  lastname <space> firstname should show.
                        if (PhoneServiceUtilities.hasKoreanSubString(normalisedDisplayName)
                                || PhoneServiceUtilities.hasChineseSubString(normalisedDisplayName)
                                || PhoneServiceUtilities.hasJapaneseSubString(normalisedDisplayName)) {
                            //Do nothing
                        } else {
                            normalisedDisplayName = PhoneServiceUtilities
                                    .getContactNameForApacRegionWithSpace(givenName, familyName);
                        }
                    }
                    contactEntry.setContactName(contactName);

                    //Converting both text to lowercase for performing the search with ignoring the case.
                    String formattedName;

                    // format rules are applicable for contact name in different market areas,
                    // so find start occurrence of search text based on the formatted name
                    // NAFTA and LATAM have First Name, Last Name and EMEA has Last Name, First Name
                    // formattedName = PhoneServiceUtilities.getContactNameForRegion(marketArea,
                    // contactFirstName, contactLastName);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "NormalisedDisplayName : "
                            + normalisedDisplayName);
                    formattedName = normalisedDisplayName;
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_DBHELPER_FORMATTED_SEARCH_TEXT,
                            "formattedSearchText :" + formattedName, Log.INFO);
                    String lowerCaseDisplayName = formattedName.toLowerCase(Locale.getDefault());
                    String lowercaseSearchText = searchText.toLowerCase(Locale.getDefault());
                    int startOccurrence;
                    int endOccurrence;
                    startOccurrence = lowerCaseDisplayName.indexOf(lowercaseSearchText,
                            PhoneServiceConstants.DEFAULT_INDEX_ZERO);
                    endOccurrence = startOccurrence + searchText.length();
                    contactEntry.setStartOccurrenceIndex(startOccurrence);
                    contactEntry.setEndOccurrenceIndex(endOccurrence);
                    searchList.add(contactEntry);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "ContactsDbHelper_getSearchListByName()_Invalid mimeType : " + mimeType);
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSLBNM_MIME_TYPE_NULL_OR_INVALID);
                }
            } while (cursor.moveToNext());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Cursor is null!");
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GSLBNM_CRSR_NULL);
        }
        return searchList;
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump from DB
     * @param deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    public List<AbcSectionIndex> getAvailableCharactersFromDb(String deviceId) {
        List<AbcSectionIndex> sectionIndexFromDb = new ArrayList<>();
        List<String> characterList = new ArrayList<>();
        HashMap<String, AbcSectionIndex> abcSectionIndexHashMap = new HashMap<>();
        if (deviceId != null) {
            sLoggerInstance.info(PhoneServiceLogIds
                    .CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_FOR_DEVICE_ID, deviceId);
            //Should be handled for EMEA, LATAM on display name.
            String queryToGetSearchResult = getQueryForCharacterCount(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "QueryOfAbc: "
                    + queryToGetSearchResult);
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.DATA)
                    && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
                Cursor cursor = db.rawQuery(queryToGetSearchResult, null);
                try {
                    if (cursor != null && !cursor.isClosed()) {
                        if (cursor.moveToFirst() && cursor.getCount()
                                > PhoneServiceConstants.COUNT_ZERO) {
                            do {
                                String characterValue = cursor.getString(cursor.getColumnIndex(CONTACT_CHARACTER));
                                int contactCount = cursor.getInt(cursor.getColumnIndex(CONTACT_COUNT));
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "characterValue = "
                                        + characterValue + ", count : " + contactCount);
                                if (characterValue != null && !characterValue.isEmpty()) {
                                    characterList.add(characterValue);
                                    String normalisedCharacter = getNormalisedSearchText(characterValue);
                                    String finalCharacter = PhoneServiceUtilities
                                            .getFinalNormalizedCharacter(normalisedCharacter);
                                    if (abcSectionIndexHashMap != null
                                            && abcSectionIndexHashMap.get(finalCharacter) != null) {
                                        // AbcSectionIndex already exists for this character
                                        AbcSectionIndex existingAbcSectionIndexItem =
                                                abcSectionIndexHashMap.get(finalCharacter);
                                        int itemIndex = existingAbcSectionIndexItem.getIndex() + contactCount;
                                        existingAbcSectionIndexItem.setIndex(itemIndex);
                                        abcSectionIndexHashMap.put(finalCharacter,
                                                existingAbcSectionIndexItem);
                                        sLoggerInstance.info(PhoneServiceLogIds
                                                        .PS_DBHELPER_AVAILABLE_CHAR_LIST,
                                                "availableCharSize : " + abcSectionIndexHashMap.size());

                                    } else {
                                        AbcSectionIndex abcSectionIndex = new AbcSectionIndex(finalCharacter,
                                                contactCount);
                                        // add AbcSectionIndex to map against each character
                                        abcSectionIndexHashMap.put(finalCharacter, abcSectionIndex);
                                    }
                                }
                            } while (cursor.moveToNext());
                            //If the contents are available then the list is being sorted alphabetically

                            if (abcSectionIndexHashMap != null && abcSectionIndexHashMap.size()
                                    > PhoneServiceConstants.COUNT_ZERO) {
                                Map<String, AbcSectionIndex> sortedMap = new TreeMap<>(abcSectionIndexHashMap);
                                sectionIndexFromDb = new ArrayList<>(sortedMap.values());
                                mAbcCharactersListMap.put(deviceId, characterList);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sectionIndexMap = "
                                        + Arrays.toString(abcSectionIndexHashMap.keySet().toArray()));
                                sLoggerInstance.info(PhoneServiceLogIds
                                                .PS_DBHELPER_ABC_SECTION_INDEX,
                                        "sectionIndexMap : " + Arrays
                                                .toString(abcSectionIndexHashMap.keySet().toArray()));
                            }
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GACFD_CRSR_MOVE_TO_NEXT);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor is null");
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_GACFD_SRCH_CRSR_NULL);
                    }
                } catch (SQLException sqlException) {
                    TraceLog.exceptionLog("GACFDB ", sqlException);
                    sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_GACFDB_EXCEPTION,
                            sqlException.getMessage());
                } finally {
                    if (cursor != null) {
                        cursor.close();
                        cursor = null;
                    }
                }
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds.CDH_GACFD_DB_NULL);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GACFD_DVC_ID_NULL);
        }
        sLoggerInstance.info(PhoneServiceLogIds
                .CONTACT_DB_HELPER_ABC_JUMP_GET_CHARACTERS_SIZE, sectionIndexFromDb.size());
        return sectionIndexFromDb;
    }

    /**
     * @brief Method to get character list for abc jump keyboard
     * @param deviceId : represents the device Id
     * @return {@List 0f String} : List of characters
     */

    public List<String> getAbcCharactersList(String deviceId) {
        TraceLog.entryLog();
        List<String> characterList = new ArrayList<>();
        if (mAbcCharactersListMap != null && mAbcCharactersListMap.get(deviceId) != null) {
            characterList = mAbcCharactersListMap.get(deviceId);
        }
        TraceLog.exitLog();
        return characterList;
    }

    /**
     * @brief Method to set character list for abc jump keyboard
     * @param characterList : ABC jump character list.
     * @param deviceId : represents the device Id.
     */
    public void setAbcCharacterList(List<String> characterList, String deviceId) {
        if (deviceId != null && !deviceId.isEmpty() && characterList != null) {
            mAbcCharactersListMap.put(deviceId, characterList);
        } else {
            sLoggerInstance.info(
                    PhoneServiceLogIds.CDH_SAC_DEVICE_LIST_EMPTY);
        }
    }

    /**
     * @brief Method to get query  for fetching characters and its count from DB.
     * @param deviceId : represents the device id.
     * @return String : return query as string.
     */
    private String getQueryForCharacterCount(String deviceId) {

        // CACDF-30142 : OP-1161 - [HMI] - Phonebook contacts is not in alphabetic order
        // ABC jump query is modified using display name concept.
        return String.format(QUERY_SELECT_CONTACT_COUNT_FOR_EACH_CHARACTERS_JUMP,
                DataColumn.DATA1,
                CONTACT_CHARACTER, CONTACT_COUNT,
                DataColumn.DATA1,
                PhoneServiceConstants.TableName.DATA, PhoneServiceConstants.TableName.RAW_CONTACTS,
                PhoneServiceConstants.DataColumnJoin.DATA_RAW_CONTACT_ID,
                PhoneServiceConstants.DataColumnJoin.RAW_CONTACTS_CONTACT_ID,
                DataColumn.RAW_CONTACT_ID, DataColumn.RAW_CONTACT_ID, PhoneServiceConstants.TableName.DATA,
                PhoneServiceConstants.TableName.RAW_CONTACTS, PhoneServiceConstants.DataColumnJoin.DATA_RAW_CONTACT_ID,
                PhoneServiceConstants.DataColumnJoin.RAW_CONTACTS_CONTACT_ID, DataColumn.DATA1,
                DataColumn.MIME_TYPE, PhoneServiceConstants.MimeType.NAME,
                PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME, deviceId,
                DataColumn.MIME_TYPE, PhoneServiceConstants.MimeType.NAME, DataColumn.DATA1, DataColumn.DATA1,
                DataColumn.DATA2, PhoneServiceConstants.TableName.DATA,
                PhoneServiceConstants.TableName.RAW_CONTACTS, PhoneServiceConstants.DataColumnJoin.DATA_RAW_CONTACT_ID,
                PhoneServiceConstants.DataColumnJoin.RAW_CONTACTS_CONTACT_ID, DataColumn.RAW_CONTACT_ID,
                DataColumn.RAW_CONTACT_ID,
                PhoneServiceConstants.TableName.DATA, PhoneServiceConstants.TableName.RAW_CONTACTS,
                PhoneServiceConstants.DataColumnJoin.DATA_RAW_CONTACT_ID,
                PhoneServiceConstants.DataColumnJoin.RAW_CONTACTS_CONTACT_ID,
                DataColumn.DATA1, DataColumn.MIME_TYPE,
                PhoneServiceConstants.MimeType.NAME, PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                deviceId, DataColumn.MIME_TYPE,
                PhoneServiceConstants.MimeType.NUMBER, DataColumn.RAW_CONTACT_ID,
                DataColumn.DATA1
        );
    }




    /**
     * @brief Method used for checking whether table if exists.
     * @param tableName : Represents the table name.
     * @return boolean : Returns the table existing status.
     */
    public synchronized boolean isTableExists(String tableName) {
        boolean status = false;
        SQLiteDatabase database = getSqLiteDbInstance();
        if (database != null && database.isOpen()) {
            String queryToCheckTableStatus = String.format(
                    "SELECT name FROM sqlite_master WHERE type='table' and name = '%s'",
                    tableName);

            Cursor cursor = database.rawQuery(queryToCheckTableStatus, null);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "queryToCheckTableStatus " + queryToCheckTableStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "cursor " + cursor);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    //CACDF-165232: Fix to avoid exception due to connection pool closed issue.
                    if (cursor.moveToFirst()
                            && cursor.getCount() > PhoneServiceConstants.COUNT_ZERO) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor count " + cursor.getCount());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "cursor toString " + cursor.toString());
                        status = true;
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CDH_ITE_CRSR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds.CDH_ITE_SRCH_CRSR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_ITE_DATABASE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "status " + status);
        sLoggerInstance.warn(PhoneServiceLogIds.CDH_IS_TABLE_EXISTS, "Status: " + status);
        return status;
    }

    /**
     * @brief Method to get contact id for hashcode.
     * @param hashcode : hashcode of contact
     * @return int : Contact id for hashcode.
     */
    public int getContactIdForHashcode(int hashcode) {
        TraceLog.entryLog();
        int contactId = PhoneServiceConstants.INVALID_VALUE;
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            String queryContactId = String.format(QUERY_SELECT_CONTACT_ID_FOR_HASHCODE,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                    PhoneServiceConstants.TableName.RAW_CONTACTS,
                    PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE, hashcode);
            Cursor cursor = db.rawQuery(queryContactId, null);
            try {
                if ((cursor != null) && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            contactId = cursor.getInt(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.CONTACT_ID));
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_CURSOR_NULL);

                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "db is null");
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_DB_NULL);

        }
        sLoggerInstance.info(PhoneServiceLogIds
                .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID, contactId);
        TraceLog.exitLog();
        return contactId;

    }

    /**
     * @brief Method to get contact image for id.
     * @param contactId : contact id.
     * @return byte[] : Returns the byte[] of contact.
     */
    public byte[] getContactImageForId(int contactId) {
        TraceLog.entryLog();
        byte[] contactImage = null;
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.DATA)) {
            String selection = String.format(CONTACT_IMAGE_FETCH_QUERY, PhoneConstants.DataColumn.RAW_CONTACT_ID,
                    contactId, PhoneConstants.DataColumn.DATA15);
            Cursor cursor = db.query(PhoneServiceConstants.TableName.DATA,
                    new String[]{ DataColumn.DATA15}, selection, null, null,
                    null, null);
            try {
                if ((cursor != null) && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        contactImage = cursor.getBlob(cursor.getColumnIndex(
                                PhoneConstants.DataColumn.DATA15));
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_CONTACT_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_CONTACT_IMAGE_CURSOR_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_GET_CONTACT_IMAGE_DB_NULL);
        }
        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_HELPER_GET_CONTACT_IMAGE_ARRAY,
                String.valueOf(contactImage));
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "image " + contactImage);

        TraceLog.exitLog();
        return contactImage;
    }


    /**
     * @brief Method to update contact image for contact.
     * @param contactImage : image to update
     * @param contactId : contact id.
     * @param update : indicates whether is new or anupdate
     */
    public void updateContactImage(byte[] contactImage, int contactId, boolean update) {
        TraceLog.entryLog();
        try {
            if (contactId != PhoneServiceConstants.INVALID_VALUE) {
                SQLiteDatabase db = getSqLiteDbInstance();
                if (db != null && db.isOpen()
                        && isTableExists(PhoneServiceConstants.TableName.DATA)) {
                    db.beginTransaction();
                    if (contactImage != null && contactImage.length > PhoneServiceConstants.COUNT_ZERO) {
                        ContentValues photo = new ContentValues();
                        photo.put(DataColumn.DATA15, contactImage);
                        if (update) {
                            db.update(PhoneServiceConstants.TableName.DATA, photo, DataColumn.MIME_TYPE
                                    + CONST_EQUALS + CONST_SINGLE_QOUTE + PhoneServiceConstants.MimeType.PHOTO
                                    + CONST_SINGLE_QOUTE + PhoneServiceConstants.CONST_AND + DataColumn.RAW_CONTACT_ID
                                    + CONST_EQUALS + contactId, null);
                        } else {
                            ContentValues insert = new ContentValues();
                            insert.put(DataColumn.RAW_CONTACT_ID, contactId);
                            insert.put(DataColumn.MIME_TYPE,
                                    PhoneServiceConstants.MimeType.PHOTO);
                            insert.put(Photo.CONTACT_PHOTO, contactImage);
                            db.insert(PhoneServiceConstants.TableName.DATA, null, insert);
                        }
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_UPDATE_CONTACT_IMAGE_NULL);
                    }
                    db.setTransactionSuccessful();
                    db.endTransaction();
                } else {
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_UPDATE_CONTACT_IMAGE_DB_NULL);
                }
            }
        } catch (SQLiteException sqliteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG + " updateContactImage ",
                    sqliteException);
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_IFCT_EXCEPTION,
                    sqliteException.getMessage());
            resetDbInstanceOnException();
            TraceLog.exitLog();

        }
    }

    /**
     * @brief Method used for remove images for contact id.
     * @param deviceId : device id.
     * @param hashcodeList : list of contact hashcode
     */
    public void removeImageForIds(String deviceId, ArrayList<Integer> hashcodeList) {
        if (deviceId != null) {
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen()
                    && isTableExists(PhoneServiceConstants.TableName.DATA)) {
                db.beginTransaction();
                ArrayList<Integer> contactIds = getContactIdListFromHashcode(deviceId, hashcodeList);
                String queryRemoveImage = String.format(QUERY_REMOVE_IMAGE_OF_CONTACTS,
                        PhoneServiceConstants.TableName.DATA,
                        DataColumn.DATA15,
                        null,
                        DataColumn.RAW_CONTACT_ID,
                        TextUtils.join(PhoneServiceConstants.RECENT_COMMA, contactIds));
                db.execSQL(queryRemoveImage);
                db.setTransactionSuccessful();
                db.endTransaction();
            } else {
                sLoggerInstance.warn(PhoneServiceLogIds
                        .PS_CONTACTS_DB_HELPER_REMOVE_CONTACT_IMAGE_DB_NULL);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_REMOVE_IMAGE_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method to get ids of contact with images.
     * @param deviceId : device id.
     * @return Arraylist : Returns the list contact ids with images.
     */
    public ArrayList<Integer> getIdForExistingContactWithImages(String deviceId) {
        ArrayList<Integer> contactIds = new ArrayList<>();
        String queryToGetIdList = String.format(QUERY_SELECT_ID_CONTACT_WITH_IMAGE,
                DataColumn.RAW_CONTACT_ID,
                PhoneServiceConstants.TableName.DATA,
                DataColumn.DATA15);
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            Cursor cursor = db.rawQuery(queryToGetIdList, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            int contactId = cursor.getInt(cursor.getColumnIndex(
                                    DataColumn.RAW_CONTACT_ID));
                            if (contactId != PhoneServiceConstants.DEFAULT_VALUE) {
                                contactIds.add(contactId);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_DB_NULL);
        }
        sLoggerInstance.info(PhoneServiceLogIds
                .PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_LIST_SIZE, contactIds.size());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contact id size" + contactIds.size());
        return contactIds;
    }

    /**
     * @brief Method to get hashcode of contact with images.
     * @param deviceId : device id.
     * @return Arraylist : Returns the list contact hashcode with images.
     */
    public ArrayList<Integer> getHashCodeForExistingContactWithImages(String deviceId) {
        ArrayList<Integer> hashCodeList = new ArrayList<>();
        List<Integer> contactIds = getIdForExistingContactWithImages(deviceId);
        String queryToGetIdList = String.format(QUERY_SELECT_HASHCODE_CONTACT_WITH_IMAGE,
                PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE,
                PhoneServiceConstants.TableName.RAW_CONTACTS,
                PhoneServiceConstants.RawContactsColumn.ACCOUNT_NAME,
                deviceId,
                PhoneServiceConstants.RawContactsColumn.CONTACT_ID,
                TextUtils.join(PhoneServiceConstants.RECENT_COMMA, contactIds));
        SQLiteDatabase db = getSqLiteDbInstance();
        if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.RAW_CONTACTS)) {
            Cursor cursor = db.rawQuery(queryToGetIdList, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if ((cursor.moveToFirst())) {
                        do {
                            int hashCode = cursor.getInt(cursor.getColumnIndex(
                                    PhoneServiceConstants.RawContactsColumn.CONTACT_HASHCODE));
                            if (hashCode != PhoneServiceConstants.DEFAULT_VALUE) {
                                hashCodeList.add(hashCode);
                            }
                        } while (cursor.moveToNext());
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "cursor is null");
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                    cursor = null;
                }
            }

            sLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_DB_NULL);
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CDH_GET_HASH_CODE_DB_NULL);
        }
        sLoggerInstance.info(PhoneServiceLogIds
                .PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_LIST_SIZE, hashCodeList.size());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "id size" + hashCodeList.size());
        return hashCodeList;
    }

    /**
     * @brief Method to reset the db instance if any exception is thrown
     */
    private void resetDbInstanceOnException() {
        //resetting sqlite db instance if created instance throws an exception
        if (sSqLiteDatabase != null) {
            sSqLiteDatabase.close();
            sSqLiteDatabase = null;
        }
        sSqLiteDatabase = this.getWritableDatabase();
    }

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutData : represents shortcut ids from db insertion
     */
    public void addShortcuts(List<FavoriteContactData> shortcutData) {
        TraceLog.entryLog();
        try {
            SQLiteDatabase db = getSqLiteDbInstance();
            if (db != null && db.isOpen() && isTableExists(PhoneServiceConstants.TableName.DATA)) {
                db.beginTransaction();
                try {
                    for (FavoriteContactData favoriteContactData : shortcutData) {
                        if (favoriteContactData != null) {
                            String updateFavContactQuery = String.format(QUERY_UPDATE_FAVORITE_VALUE,
                                    PhoneServiceConstants.TableName.DATA,
                                    DataColumn.IS_SHORTCUT, PhoneServiceConstants.INDEX_ONE,
                                    DataColumn.SHORTCUT_ID,
                                    favoriteContactData.getShortcutId(),
                                    DataColumn.RAW_CONTACT_ID,
                                    favoriteContactData.getContactId(), DataColumn.DATA1,
                                    favoriteContactData.getContactNumber(), DataColumn.DATA2,
                                    favoriteContactData.getContactType());

                            db.execSQL(updateFavContactQuery);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "insertFavoriteContactToTable query: " + updateFavContactQuery);
                        }
                    }
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }

            }
        } catch (SQLiteException sqliteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG + " insertFavoriteContactToTable ",
                    sqliteException);
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CDBH_UCI_EXCEPTION,
                    sqliteException.getMessage());
            resetDbInstanceOnException();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialize values.
     */
    private void init() {
        TraceLog.entryLog();
        getSqLiteDbInstance();
        TraceLog.exitLog();
    }
}
