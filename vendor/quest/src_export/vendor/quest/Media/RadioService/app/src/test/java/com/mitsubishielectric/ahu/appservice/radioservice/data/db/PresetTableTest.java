/**
 * @file       PresetTableTest.java
 * @brief      This class is for creating table in SQLite  database for mixed preset.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Harish Kumar K
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioUtils;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteReadOnlyDatabaseException;
import android.net.Uri;
import android.test.mock.MockCursor;

import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SQLiteDatabase.class,
        LogUtility.class,
        RadioServiceDatabase.class,RadioMetadata.class,Uri.class,Cursor.class,ContentResolver.class,
        RadioFrameworkListener.class,RadioServiceManager.class,JSONObject.class,PresetTable.class,
        RadioFrameworkDiagEngListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class PresetTableTest {

    /**
     * Member variable for keeping pty_code
     */
    private static final int CONSTANT_PRESET_CODE = 5;

    /**
     * Member variable for keeping LOGICAL_ID
     */
    private static final long LOGICAL_ID = 1009;

    /**
     * Member variable for keeping LOGICAL_ID_TYPE
     */
    private static final int LOGICAL_ID_TYPE = 3;

    /**
     * Member variable for keeping PHYSICAL_ID
     */
    private static final long PHYSICAL_ID = 1005;

    /**
     * Member variable for keeping PHYSICAL_ID_TYPE
     */
    private static final int PHYSICAL_ID_TYPE = 0;

    /**
     * Constant constant defining WHERE_CLAUSE
     */
    private static final String WHERE_CLAUSE = " = ?";

    /**
     * Constant valu holding raww query to fetch preset list.
     */
    public static final String SELECT_FROM_PRESET_LIST = "select * from presetList";

    /**
     * Constant value to denote string Zero
     */
    public static final String STRING_ZERO_VALUE = "0";


    /**
     * Member variable for keeping station name
     */
    private static  String mStationName = "DAB Dasding";


    /**
     * Member variable for keeping genre name
     */
    private static  String mGenreName = "DAB Dasding";


    /**
     * Member variable for keeping table name.
     */
    private static final String TABLE_NAME = "presetList";

    /**
     * Member variable for keeping the instance of SQLiteDatabase.
     */
    @Mock
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * Member variable for keeping the instance of JSONObject.
     */
    @Mock
    private JSONObject mJsonObject;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of ContentValues.
     */
    @Mock
    private ContentValues mValues;

    /**
     * Member variable for keeping the instance of PtyTable.
     */
    private PresetTable  mPresetTable;

    /**
     * Member variable for keeping the instance of RadioServiceDatabase.
     */
    @Mock
    private RadioServiceDatabase mRadioServiceDatabase;

    /**
     * Member variable for keeping the instance of ContentResolver.
     */
    @Mock
    private ContentResolver mContentResolver;

    /**
     * Member variable for keeping the instance of Cursor.
     */
    @Mock
    private Cursor mCursor;

    /**
     * Member variable for keeping the instance of Uri.
     */
    @Mock
    private Uri mContentUri;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of mRadioFrameworkListener.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener.
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;

    /**
     * @brief Setting up instances.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));

        PowerMockito.mockStatic(RadioServiceDatabase.class);
        when(RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext)).thenReturn(mRadioServiceDatabase);
        when(RadioServiceDatabase.getSqLiteDbInstance()).thenReturn(mSqLiteDatabase);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = PowerMockito.mock(RadioServiceManager.class);
        Mockito.when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        mPresetTable = new PresetTable(mContext);
    }

    /**
     *  @brief Method to Create table
     */
    @Test
    public void test_createTable() {
        mPresetTable.createTable(mSqLiteDatabase);
        mRadioServiceDatabase.onCreate(mSqLiteDatabase);
        verify(mRadioServiceDatabase, times(1)). onCreate(mSqLiteDatabase);
        Mockito.verifyNoMoreInteractions(mRadioServiceDatabase);
    }

    /**
     * @brief Method to dropTable
     */
    @Test
    public void test_dropTable() {
        mPresetTable.dropTable(mSqLiteDatabase);
        mRadioServiceDatabase.closeDb();
        verify(mRadioServiceDatabase, times(1)). closeDb();
    }

    /**
     * @brief Method to getPtyInfo
     */
    @Test
    public void test_getPresetWithId() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        String countQuery = "SELECT * FROM " + TABLE_NAME + " where "
                + RadioConstants.COLUMN_PRESET_INDEX + "=" + CONSTANT_PRESET_CODE;
        Cursor cursor = mock(MockCursor.class);

        when(RadioServiceManager
                .getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
       when(mRadioServiceManager.getMarketType()).thenReturn(1);
       when(RadioUtils.getTotalPresetCount(1,mContext)).thenReturn(1);


        when(cursor.moveToFirst())
                .thenReturn(true);
        when(mSqLiteDatabase.rawQuery(countQuery,null)).thenReturn(cursor);
        mPresetTable.getPresetWithId(CONSTANT_PRESET_CODE);
        Assert.assertNotNull(mPresetTable.getPresetWithId(CONSTANT_PRESET_CODE));
    }

    /**
     * @brief Method to insert data
     */
    @Test
    public void test_insert() {
        PresetList presetList = new PresetList();
        StationIdInfo stationIdInfo  = new StationIdInfo();
        presetList.setPresetIndex(CONSTANT_PRESET_CODE);
        presetList.setBand(RadioConstants.Band.BAND_DAB);
        presetList.setFrequency(RadioConstants.AM_LOWER_FREQUENCY);
        presetList.setStationName(mStationName);
        presetList.setGenreName(mGenreName);
        stationIdInfo.setLogicalid(LOGICAL_ID);
        stationIdInfo.setLogicalidtype(LOGICAL_ID_TYPE);
        stationIdInfo.setPhysicalid(PHYSICAL_ID);
        stationIdInfo.setPhysicalidtype(PHYSICAL_ID_TYPE);
        presetList.setId(stationIdInfo);
        mPresetTable.insert(presetList);
    }

    /**
     * @brief Method to getNumberOfRows
     */
    @Test
    public void test_getNumberOfRows() {
        String countQuery = "SELECT  * FROM " + TABLE_NAME;
        when(mSqLiteDatabase.rawQuery(countQuery, null)).thenReturn(mCursor);
        when(mCursor.getCount()).thenReturn(RadioConstants.ONE_VALUE);
        mPresetTable.getNumberOfRows();
        mRadioServiceDatabase.closeDb();
        verify(mRadioServiceDatabase, times(1)). closeDb();
    }

    /**
     * @brief Method to update
     */
    @Test
    public void test_update() {
        PresetList presetList = new PresetList();
        StationIdInfo stationIdInfo  = new StationIdInfo();
        presetList.setPresetIndex(CONSTANT_PRESET_CODE);
        presetList.setBand(RadioConstants.Band.BAND_DAB);
        presetList.setFrequency(RadioConstants.AM_LOWER_FREQUENCY);
        presetList.setStationName(mStationName);
        presetList.setGenreName(mGenreName);
        stationIdInfo.setLogicalid(LOGICAL_ID);
        stationIdInfo.setLogicalidtype(LOGICAL_ID_TYPE);
        stationIdInfo.setPhysicalid(PHYSICAL_ID);
        stationIdInfo.setPhysicalidtype(PHYSICAL_ID_TYPE);
        presetList.setId(stationIdInfo);
        mPresetTable.update(presetList);
    }

    /**
     * @brief Method to test exception occured while db update
     */
    @Test
    public void test_exception_in_update() {
        PresetList presetList = new PresetList();

        StationIdInfo stationIdInfo  = new StationIdInfo();
        stationIdInfo.setLogicalid(LOGICAL_ID);
        stationIdInfo.setLogicalidtype(LOGICAL_ID_TYPE);
        stationIdInfo.setPhysicalid(PHYSICAL_ID);
        stationIdInfo.setPhysicalidtype(PHYSICAL_ID_TYPE);
        presetList.setId(stationIdInfo);
        when(mSqLiteDatabase.update(TABLE_NAME, null,
                RadioConstants.COLUMN_PRESET_INDEX + WHERE_CLAUSE,
                new String[]{String.valueOf(presetList.getPresetIndex())})).thenThrow( SQLiteReadOnlyDatabaseException.class);
        mPresetTable.update(presetList);
    }


    /**
     * @brief Method to test getPresetList()
     */
    @Test
    public void test_getPresetList() {
        when(mSqLiteDatabase.rawQuery(SELECT_FROM_PRESET_LIST, null)).thenReturn(mCursor);
        when(mCursor.moveToNext()).thenReturn(Boolean.TRUE).thenReturn(Boolean.FALSE);
        when(mCursor.getColumnIndex(RadioConstants.RADIO_KEY_FREQUENCY)).thenReturn(RadioConstants.DEFAULT_VALUE);
        when(mCursor.getString(RadioConstants.DEFAULT_VALUE)).thenReturn(STRING_ZERO_VALUE);


        mPresetTable. getPresetList();
    }

    /**
     * @brief Method to test getPresetData().
     */
    @Test
    public void test_getPresetData() throws Exception {
       PowerMockito.mockStatic(Uri.class);
       PowerMockito.mockStatic( Cursor.class);
       PowerMockito.mockStatic(ContentResolver.class);
       PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
       PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        when(mContext.getContentResolver()).thenReturn(mContentResolver);
        when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        when(mCursor.moveToFirst()).thenReturn(true);

        mPresetTable.getPresetData();
    }

    /**
     * @brief Method to test getPresetData().
     */
    @Test
    public void test_getPresetData_cursor_move_to_first_false() throws Exception {
       PowerMockito.mockStatic(Uri.class);
       PowerMockito.mockStatic( Cursor.class);
       PowerMockito.mockStatic(ContentResolver.class);
       PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
       PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        when(mContext.getContentResolver()).thenReturn(mContentResolver);
        when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        when(mCursor.moveToFirst()).thenReturn(false);

        mPresetTable.getPresetData();
    }

    /**
     * @brief Method to test getPresetData().
     */
    @Test
    public void test_getPresetData_Uri_null() throws Exception {
       PowerMockito.mockStatic(Uri.class);
       PowerMockito.mockStatic( Cursor.class);
       PowerMockito.mockStatic(ContentResolver.class);
       PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
       PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        when(Uri.parse(presetUrl)).thenReturn(null);

        when(mContext.getContentResolver()).thenReturn(mContentResolver);
        when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        when(mCursor.moveToFirst()).thenReturn(false);

        mPresetTable.getPresetData();
    }

    /**
     * @brief Method to test getPresetData().
     */
    @Test
    public void test_getPresetData_Cursor_null() throws Exception {
       PowerMockito.mockStatic(Uri.class);
       PowerMockito.mockStatic( Cursor.class);
       PowerMockito.mockStatic(ContentResolver.class);
       PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
       PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        when(mContext.getContentResolver()).thenReturn(mContentResolver);
        when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(null);


        mPresetTable.getPresetData();
        verify(mLogUtility, atLeastOnce()).warn(anyInt(), anyString());
    }

    /**
     * @brief Method to test parseJsonData()
     */
    @Test
    public void test_parseJsonData() throws Exception {
        String testJson = "{\"test\":123}";
        PowerMockito.mockStatic(JSONObject.class);
        PowerMockito.whenNew(JSONObject.class).withArguments(testJson).thenReturn(mJsonObject);
        try {
            mPresetTable.parseJsonData(testJson);
        } catch (Exception e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }
}
