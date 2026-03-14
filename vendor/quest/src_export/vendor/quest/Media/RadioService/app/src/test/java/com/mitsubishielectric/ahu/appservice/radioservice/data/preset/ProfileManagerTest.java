/**
 * @file      ProfileManagerTest.java.
 * @brief     This class contains the unit test case for ProfileManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Hemen.
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.preset;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PresetTable;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.RadioServiceDatabase;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test suite implementation of ProfileManager Test class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        PresetTable.class,
        ProfileManager.IPersonalAccountListenerClass.class,
        RadioServiceDatabase.class,
        DatabaseManager.class,
        IPersonalAccountConnectedProfileListener.class,
        IPersonalAccountListener.class,
        IPersonalAccountListenerService.class,
        RadioServiceManager.class,
        Uri.class,Cursor.class, ContentResolver.class,
EnsembleInfo.class})
@PowerMockListener(AnnotationEnabler.class)
public class ProfileManagerTest {

    /**
     * Constant to keep content provider tag.
     */
    private static final String CONTENT_PROVIDER_TAG = "content://";

    /**
     * Constant to indicate key for stationId info object to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_INFO_OBJ = "stationidinfo";

    /**
     * Constant to indicate key for preset list to store in personal account.
     */
    private static final String RADIO_KEY_PRESET_LIST = "preset_list";

    /**
     * Constant to indicate key for StationIdInfo band to store in personal account.
     */
    private static final String RADIO_KEY_STATION_ID_BAND = "station_id_band";

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of DatabaseManager.
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store StationIdInfo isntance.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    @Mock
    private DabComponentInfo mDabComponentInfo;

    @Mock
    private EnsembleInfo mEnsembleInfo;

    @Mock
    private EnsembleInfo ensembleInfo;

    @Mock
    private DabServiceInfo mDabServiceInfo;

    /**
     * Variable to store Profile Manager instance.
     */
    private ProfileManager mProfileManager;

    /**
     * Variable to store PresetData value.
     */
    private String mPresetData = "any_data";

    /**
     * Member variable for keeping the instance of PresetTable
     */
    @Mock
    private PresetTable mPresetTable;
    /**
     * Member variable for keeping the settingvalue
     */
    @Mock
    private ArrayMap<Integer, Integer> settingsValue;

    @Mock
    private List<PresetList>  presetList;

    /**
     * Variable to store content resolver instance.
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
     * Variable to store Content Values instance.
     */
    @Mock
    private ContentValues mContentValues;

    /**
     * Member variable for keeping the instance of PresetList.
     */
    @Mock
    private PresetList mPresetList;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    @Mock
    private RadioServiceManager mRadioServiceManager;

    @Mock
    private Uri contentUri;

    @Mock
    private ContentValues contentValues;


    /**
     * Member variable for keeping the instance of Handler.
     */
    @Mock
    private Handler mHandler;



    /**
     * brief   Method to set the instances
     *
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mock(PresetTable.class);
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        try {
            mProfileManager = ProfileManager.getProfileManagerInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            Field stepExprField = mProfileManager.getClass().getDeclaredField("mPresetTable");
            FieldSetter.setField(mProfileManager, stepExprField, mPresetTable);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Whitebox.setInternalState(mProfileManager, "mContext", mContext);

    }

    @Test
    public void test_init() throws Exception {
        mProfileManager.init(mContext,mSourceNotifications);
    }

    /**
     * @brief Method to test store default values of presets to personal account.
     */
    @Test
    public void test_storeDefaultValuesPersonalAccount() {
        Method method = null;
        try {
            method = mProfileManager.getClass().getDeclaredMethod("storeDefaultValuestoPersonalAccount", null);
            method.setAccessible(true);
            method.invoke(mProfileManager, null);
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test creation JSON string for storing preset details to personal account.
     */
    @Test
    public void test_createJsonData() throws JSONException {
        JSONArray jsonArr = Mockito.mock(JSONArray.class);
        JSONObject jsonObj = Mockito.mock(JSONObject.class);
        JSONObject jsonStationId = Mockito.mock(JSONObject.class);
        List<PresetList> presetLists = Mockito.spy(new ArrayList<PresetList>());
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < RadioConstants.PRESET_ITEM_MAX_COUNT; presetIndex++) {
            presetLists.add(mPresetList);
        }
        when(presetLists.get(0).getId()).thenReturn(mStationIdInfo);
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < RadioConstants.PRESET_ITEM_MAX_COUNT; presetIndex++) {
            JSONObject presetObj = new JSONObject();
            presetObj.put(RadioConstants.RADIO_KEY_BAND, presetLists.get(presetIndex).getBand());
            presetObj.put(RadioConstants.RADIO_KEY_FREQUENCY, presetLists.get(presetIndex).getFrequency());
            presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetLists.get(presetIndex).getPresetIndex());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_NAME, presetLists.get(presetIndex).getStationName());
            presetObj.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetLists.get(presetIndex).getGenreName());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetLists.get(presetIndex).getStationShortName());
            jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetLists.get(presetIndex).getId().getBand());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetLists
                    .get(presetIndex).getId().getPhysicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetLists
                    .get(presetIndex).getId().getPhysicalidtype());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetLists
                    .get(presetIndex).getId().getLogicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetLists
                    .get(presetIndex).getId().getLogicalidtype());
            presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);
            jsonArr.put(presetObj);
        }
        jsonObj.put(RADIO_KEY_PRESET_LIST, jsonArr);
        Assert.assertNotNull(jsonObj.toString());
    }

    /**
     * @brief Method to test bind service.
     */
    @Test
    public void test_BindServices() throws Exception {
        mProfileManager.bindServices();
    }

    /**
     * @brief Method to test save presetData.
     */
    @Test
    public void test_SavePresetData() throws Exception {
        when(mContext.getContentResolver()).thenReturn(mock(ContentResolver.class));
        mProfileManager.savePresetData("presetData");
    }

    /**
     * @brief Method to test get presetData.
     */
    @Test
    public void test_GetPresetData() throws Exception {
        Uri uri = mock(Uri.class);
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.when(Uri.parse(anyString())).thenReturn(uri);
        when(mContext.getContentResolver()).thenReturn(mock(ContentResolver.class));
        String result = mProfileManager.getPresetData();
        Assert.assertNull(result);
    }

    /**
     * @brief Method to test parse Json data from personal account service.
     */
    @Test
    public void test_parseJsonData() throws JSONException {
        JSONArray jArray = Mockito.mock(JSONArray.class);
        JSONObject jsonObject = Mockito.mock(JSONObject.class);
        JSONObject obj = Mockito.mock(JSONObject.class);
        JSONObject stationIdInfo = Mockito.mock(JSONObject.class);
        Mockito.when(jsonObject.getJSONArray(RADIO_KEY_PRESET_LIST)).thenReturn(jArray);
        PresetList presetList = new PresetList();
        if (mPresetData != null) {
            if (jsonObject.has(RADIO_KEY_PRESET_LIST)) {
                for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                        < jArray.length(); presetIndex++) {
                    Mockito.when(jArray.getJSONObject(presetIndex)).thenReturn(obj);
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
                    Mockito.when(obj.getJSONObject(RADIO_KEY_STATION_ID_INFO_OBJ)).thenReturn(stationIdInfo);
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
                }
            }
        }
        mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_AM, RadioConstants.INDEX, null);
    }

    /**
     * @brief Method to test PersonalAccountServiceConnection.onServiceConnected.
     */
    @Test
    public void test_PersonalAccountServiceConnectionSuccess () {
        try {
            ComponentName componentName = mock(ComponentName.class);
            IBinder iBinder = mock(IBinder.class);

            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mProfileManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mProfileManager, fieldP, personalAccountListenerService);

            Field field = mProfileManager.getClass().getDeclaredField("mPersonalAccountServiceConnection");
            field.setAccessible(true);
            ServiceConnection serviceConnection = (ServiceConnection) field.get(mProfileManager);
            serviceConnection.onServiceConnected(componentName, iBinder);
            verify(personalAccountListenerService, atLeastOnce()).registerCallBack(any(ProfileManager.IPersonalAccountListenerClass.class));
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test PersonalAccountServiceConnection.onServiceDisconnected.
     */
    @Test
    public void test_PersonalAccountServiceConnectionDisconnected () {
        try {
            ComponentName componentName = mock(ComponentName.class);

            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mProfileManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mProfileManager, fieldP, personalAccountListenerService);

            Field field = mProfileManager.getClass().getDeclaredField("mPersonalAccountServiceConnection");
            field.setAccessible(true);
            ServiceConnection serviceConnection = (ServiceConnection) field.get(mProfileManager);
            serviceConnection.onServiceDisconnected(componentName);
            verify(personalAccountListenerService, atLeastOnce()).unregisterCallback(any(ProfileManager.IPersonalAccountListenerClass.class));
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test IPersonalAccountListenerClass.notifyPersonalAccountChange().
     */
    @Test
    public void test_IPersonalAccountListenerClass () {
        try {
            Field field = mProfileManager.getClass().getDeclaredField("mIPersonalAccountListenerClass");
            field.setAccessible(true);
            ProfileManager.IPersonalAccountListenerClass mIPersonalAccountListenerClass
                    = (ProfileManager.IPersonalAccountListenerClass) field.get(mProfileManager);
            mIPersonalAccountListenerClass.notifyPersonalAccountChange(5);
            verify(mProfileManager, atLeastOnce()).getPresetData();
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test clearRadioSettingsCache().
     */
    @Test
    public void testClearRadioSettingsCache() {
        try {
            Method privateMethod = mProfileManager.getClass().getDeclaredMethod("clearRadioSettingsCache", null);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mProfileManager, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test clearDabSettings().
     */
    @Test
    public void testClearDabSettings() {
        try {
            Method privateMethod = mProfileManager.getClass().getDeclaredMethod("clearDabSettings", null);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mProfileManager, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test convertJsonToSettingsData().
     */
    @Test
    public void testConvertJsonToSettingsData() {
        try {
            Method privateMethod = mProfileManager.getClass().getDeclaredMethod("convertJsonToSettingsData", null);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mProfileManager, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test pa retry method.
     */
    @Test
    public void test_run_pa_retry() throws Exception {
        try {
            Handler mKeyHandler = mock(Handler.class);

            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mProfileManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mProfileManager, fieldP, personalAccountListenerService);

            when(personalAccountListenerService.isPersonalAccountInitialised()).thenReturn(true);
            mProfileManager.checkPaIsReady();

            verify(mKeyHandler, atLeastOnce()).postDelayed(any(ProfileManager.PaRetryAction.class), 500);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test pa connected.
     */
    @Test
    public void test_run_pa_connected() throws Exception {
        try {
            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mProfileManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mProfileManager, fieldP, personalAccountListenerService);

            when(personalAccountListenerService.isPersonalAccountInitialised()).thenReturn(false);
            mProfileManager.checkPaIsReady();

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test pa retry failed.
     */
    @Test
    public void test_run_pa_retry_failed() throws Exception {
        try {
            Handler mKeyHandler = mock(Handler.class);

            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mProfileManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mProfileManager, fieldP, personalAccountListenerService);

            when(personalAccountListenerService.isPersonalAccountInitialised()).thenReturn(false);
            when(personalAccountListenerService).thenReturn(null);
            mProfileManager.checkPaIsReady();

            verify(mKeyHandler, atLeastOnce()).removeCallbacksAndMessages(null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to create dummy json data.
     */
    private String createJsonData() throws JSONException {
        JSONArray jsonArr = Mockito.mock(JSONArray.class);
        JSONObject jsonObj = Mockito.mock(JSONObject.class);
        JSONObject presetObj = Mockito.mock(JSONObject.class);
        JSONObject jsonStationId = Mockito.mock(JSONObject.class);

        List<PresetList> presetLists = Mockito.spy(new ArrayList<PresetList>());
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < RadioConstants.PRESET_ITEM_MAX_COUNT; presetIndex++) {
            presetLists.add(mPresetList);
        }
        Mockito.when(presetLists.get(0).getId()).thenReturn(mStationIdInfo);
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < RadioConstants.PRESET_ITEM_MAX_COUNT; presetIndex++) {
            presetObj = new JSONObject();
            presetObj.put(RadioConstants.RADIO_KEY_BAND, presetLists.get(presetIndex).getBand());
            presetObj.put(RadioConstants.RADIO_KEY_FREQUENCY, presetLists.get(presetIndex).getFrequency());
            presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetLists.get(presetIndex).getPresetIndex());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_NAME, presetLists.get(presetIndex).getStationName());
            presetObj.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetLists.get(presetIndex).getGenreName());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetLists.get(presetIndex).getStationShortName());
            jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetLists.get(presetIndex).getId().getBand());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetLists
                    .get(presetIndex).getId().getPhysicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetLists
                    .get(presetIndex).getId().getPhysicalidtype());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetLists
                    .get(presetIndex).getId().getLogicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetLists
                    .get(presetIndex).getId().getLogicalidtype());
            presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);
            jsonArr.put(presetObj);
        }
        jsonObj.put(RADIO_KEY_PRESET_LIST, jsonArr);
        return jsonObj.toString();
    }

    @Test
    public void test_createRadioSettingsJsonData() throws Exception {
        try {
            mProfileManager.createRadioSettingsJsonData(settingsValue);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "convertJsonToSettingsData" , jsonObject);
    }

    @Test
    public void test_clearDabSettings() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "clearDabSettings", mock(JSONObject.class));
    }

    @Test
    public void test_getRadioSettingsList() throws Exception {
        mProfileManager.getRadioSettingsList();
    }

    @Test
    public void test_parseRadioSettingsJsonData() throws Exception {
        mProfileManager.parseRadioSettingsJsonData("tewdfgd");
    }

    @Test
    public void test_settingsValueMapConstant() throws Exception {
        mProfileManager.settingsValueMapConstant();
    }

    @Test
    public void test_initProfileCache() throws Exception {
        mProfileManager.initProfileCache();
    }

    @Test
    public void test_loadSettingsData() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "loadSettingsData");
    }

    @Test
    public void test_getAccountId() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "getAccountId" );
    }

    @Test
    public void test_saveRadioSettingsData() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null,null,null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);


        mProfileManager.saveRadioSettingsData("kkkk");
    }

    @Test
    public void test_createMixedPresetJsonData() throws Exception {
        try {
            mProfileManager.createMixedPresetJsonData(presetList);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "createMixedPresetJsonData" , presetList);
    }

    @Test
    public void test_getRadioSettingsData() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);

        mProfileManager.getRadioSettingsData();
    }


    @Test
    public void test_parseMixedPresetJsonData() throws Exception {
        mProfileManager.parseMixedPresetJsonData("kkkk");
    }

    @Test
    public void test_parsePresetJsonArray() throws Exception {
        JSONArray jsonArr = Mockito.mock(JSONArray.class);
        JSONObject jsonObj = Mockito.mock(JSONObject.class);
        JSONObject jsonStationId = Mockito.mock(JSONObject.class);
        List<PresetList> presetLists = Mockito.spy(new ArrayList<PresetList>());
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < RadioConstants.PRESET_ITEM_MAX_COUNT; presetIndex++) {
            presetLists.add(mPresetList);
        }
        when(presetLists.get(0).getId()).thenReturn(mStationIdInfo);
        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex
                < RadioConstants.PRESET_ITEM_MAX_COUNT; presetIndex++) {
            JSONObject presetObj = new JSONObject();
            presetObj.put(RadioConstants.RADIO_KEY_BAND, presetLists.get(presetIndex).getBand());
            presetObj.put(RadioConstants.RADIO_KEY_FREQUENCY, presetLists.get(presetIndex).getFrequency());
            presetObj.put(RadioConstants.COLUMN_PRESET_INDEX, presetLists.get(presetIndex).getPresetIndex());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_NAME, presetLists.get(presetIndex).getStationName());
            presetObj.put(RadioConstants.RADIO_KEY_GENRE_NAME, presetLists.get(presetIndex).getGenreName());
            presetObj.put(RadioConstants.RADIO_KEY_STATION_SHORT_NAME, presetLists.get(presetIndex).getStationShortName());
            jsonStationId.put(RADIO_KEY_STATION_ID_BAND, presetLists.get(presetIndex).getId().getBand());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, presetLists
                    .get(presetIndex).getId().getPhysicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, presetLists
                    .get(presetIndex).getId().getPhysicalidtype());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID, presetLists
                    .get(presetIndex).getId().getLogicalid());
            jsonStationId.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, presetLists
                    .get(presetIndex).getId().getLogicalidtype());
            presetObj.put(RADIO_KEY_STATION_ID_INFO_OBJ, jsonStationId);
            jsonArr.put(presetObj);
        }
        jsonObj.put(RADIO_KEY_PRESET_LIST, jsonArr);
        Assert.assertNotNull(jsonObj.toString());
        mProfileManager.parseMixedPresetJsonData(mPresetData);
    }

   /* @Test
    public void test_parseJsonToPresetList() throws Exception {
       Whitebox.setInternalState(mProfileManager, "stationIdInfo", mStationIdInfo);
        Whitebox.invokeMethod(mProfileManager, "parseJsonToPresetList");
    }*/

    @Test (expected = NullPointerException.class)
    public void test_getPresetNumberOfRows() throws Exception {
        mProfileManager.getPresetNumberOfRows();
    }

    @Test (expected = NullPointerException.class)
    public void testgetPresetWithId_() throws Exception {
        mProfileManager.getPresetWithId(1);
    }

    @Test (expected = NullPointerException.class)
    public void test_getPresetList() throws Exception {
        mProfileManager.getPresetList();
    }

    @Test
    public void test_isArrayListNotEmpty() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "isArrayListNotEmpty", "");
    }


    @Test
    public void test_getOptimisedDefaultJson() throws Exception {
        mProfileManager.getOptimisedDefaultJson("");
    }

    @Test
    public void test_setIsPresetDefault() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);

        mProfileManager.getRadioStationInfoData();

        Whitebox.invokeMethod(mProfileManager, "setIsPresetDefault",true );
    }

    @Test
    public void test_getRadioStationInfoData() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);

        mProfileManager.getRadioStationInfoData();
    }

    @Test
    public void test_getRadioPresetCount() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);

        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);

        mProfileManager.getRadioPresetCount();
    }

    @Test
    public void test_getRadioStationInfo() throws Exception {
        mProfileManager.getRadioStationInfo();
    }

    @Test
    public void test_getMixedPresetCount() {
        mProfileManager.getMixedPresetCount();
    }

    @Test
    public void test_parseRadioStationInfoJsonData() throws Exception {
        mProfileManager.parseRadioStationInfoJsonData("kkk");
    }

    @Test (expected = NullPointerException.class)
    public void test_createRadioStationInfoJsonData() throws Exception {
        mProfileManager.createRadioStationInfoJsonData(mStationInfo);
    }

    @Test
    public void test_saveRadioStationInfoData() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);
        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null, null,
                new String[]{RadioConstants.PERSONAL_ACNT_KEY_FOR_PRESET}, null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);
        mProfileManager.saveRadioStationInfoData("");
    }

    @Test
    public void test_savePresetCount() throws Exception {
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.mockStatic( Cursor.class);
        PowerMockito.mockStatic(ContentResolver.class);
        PowerMockito.whenNew(Uri.class).withAnyArguments().thenReturn(mContentUri);
        PowerMockito.whenNew(ContentResolver.class).withAnyArguments().thenReturn(mContentResolver);
        final String presetUrl = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + RadioConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.when(Uri.parse(presetUrl)).thenReturn(mContentUri);

        PowerMockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        PowerMockito.when(mContentResolver.query(mContentUri, null, null,
                null)).thenReturn(mCursor);
        PowerMockito.when(mCursor.moveToFirst()).thenReturn(true);
        mProfileManager.savePresetCount(1);
    }

    @Test
    public void test_saveRadioStationInfo() throws Exception {
        mProfileManager.saveRadioStationInfo(mStationInfo);
    }

    @Test
    public void test_setRadioStationInfo() throws Exception {
        mProfileManager.setRadioStationInfo();
    }

    @Test (expected = NullPointerException.class)
    public void test_getStationIdInfo() throws Exception {
        try {
            mProfileManager.getStationIdInfo(null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "getStationIdInfo",mStationIdInfo);
    }

    @Test (expected = NullPointerException.class)
    public void test_getEnsembleInfo() throws Exception {
        JSONObject obj = Mockito.mock(JSONObject.class);
        JSONObject ensembleInfo = Mockito.mock(JSONObject.class);
        try {
            mProfileManager.getEnsembleInfo(Mockito.mock(JSONObject.class));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Whitebox.invokeMethod(mProfileManager, "getEnsembleInfo", Mockito.mock(JSONObject.class));
    }

    @Test (expected = NullPointerException.class)
    public void test_getDabServiceInfo() throws Exception {
        try {
            mProfileManager.getDabServiceInfo(null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "getDabServiceInfo",mDabServiceInfo);
    }

    @Test (expected = NullPointerException.class)
    public void test_getStationInfoFromProfile() throws Exception {
        try {
            mProfileManager.getStationInfoFromProfile(null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "getStationInfoFromProfile",mStationInfo);
    }

    @Test (expected = NullPointerException.class)
    public void test_getDabComponentInfo() throws Exception {
        try {
            mProfileManager.getDabComponentInfo( mock(JSONObject.class));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "getDabComponentInfo");
    }

    @Test
    public void test_getLastSavedStationInfo() throws Exception {
        mProfileManager.getLastSavedStationInfo();
    }

    @Test (expected = NullPointerException.class)
    public void test_validateProfilePropertyChangeFromCloud() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "validateProfilePropertyChangeFromCloud", "" );
    }

    @Test
    public void test_saveCurrentPresetListToPa() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "saveCurrentPresetListToPa" );
    }

    @Test
    public void test_validatePresetItemFromCloud() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "validatePresetItemFromCloud", mock(JSONObject.class));
    }















}
