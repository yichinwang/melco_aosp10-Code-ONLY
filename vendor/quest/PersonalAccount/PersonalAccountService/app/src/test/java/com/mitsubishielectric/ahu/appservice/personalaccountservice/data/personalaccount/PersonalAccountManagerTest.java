/**
 * @file PersonalAccountManagerTest.java
 * @brief Test class for PersonalAccountManager class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Anila Baby
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.ArrayMap;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountCpuCommManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountTimerHandler;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountDatabase;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountModuleInfo;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountProviderManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.PersonalAccountAudioModeManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference.PersonalAccountPreference;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference.PersonalAccountPreferenceWrapper;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub.IPersonalAccountBroadcastInterface;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.bouncycastle.asn1.x509.sigi.PersonalData;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Timer;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_ORDER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_PREFERENCE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVATAR_RAW_FILE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudData.CLOUD_DOWNLOAD_SYNC_TYPE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudData.CLOUD_UPLOAD_SYNC_TYPE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ELEVEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIFTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIFTYTHREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FOUR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_HUNDREDTWELVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_NINE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SEVEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SEVENTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SIX;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWENTY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DB_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACTIVE_ACCOUNT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_AVATAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_POP_UP_SIZE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_SECOND_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_DATA_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FALSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PRIVATE_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_6;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_SWITCH_DELAY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RADIO_PROFILE_REQUEST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SELECTED_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SXM_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.VALET_MODE_STATUS;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CONNECTED_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.COUNTRY_CODE_HONG_KONG;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_DRIVER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_SECOND_DRIVER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_SECOND_NAME;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.robolectric.RuntimeEnvironment.application;

/**
 * @brief Test class for PersonalAccountManager class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountManager.class, LogUtility.class, PersonalAccountVehicleConfigManager.class, VehicleConfigManager.class, PersonalAccountCpuCommManager.class,
        PersonalAccountDatabase.class, PersonalAccountData.class, DriverDistractionManager.class, CountDownTimer.class, PersonalAccountProviderManager.class, PersonalAccountTimerHandler.class,
        StatusBarSupport.class, VCByte.class, IPersonalAccountListener.class, IPersonalAccountCloudListener.class, IPersonalAccountConnectedProfileListener.class,
        IPersonalAccountEnggModeListener.class, PersonalAccountPreference.class, ExternalInputKeyServiceManager.class})
public class PersonalAccountManagerTest {

    /**
     * instance of VehicleConfigManager
     */
    @Mock
    VehicleConfigManager mvehicleConfigManager;

    /**
     * instance of IPersonalAccountEnggModeListener
     */
    @Mock
    private IPersonalAccountEnggModeListener mIPersonalAccountEnggModeListener;

    /**
     * instance of IPersonalAccountDealerModeListener
     */
    @Mock
    private IPersonalAccountDealerModeListener mIPersonalAccountDealerModeListener;

    /**
     * instance of PersonalAccountPreference
     */
    @Mock
    private PersonalAccountPreference mPersonalAccountPreference;

    /**
     * instance of PersonalAccountPreferenceWrapper
     */
    @Mock
    private PersonalAccountPreferenceWrapper mPersonalAccountPreferenceWrapper;

    /**
     * instance of PersonalAccountServiceConstants
     */
    PersonalAccountServiceConstants personalAccountServiceConstants;

    /**
     * instance of IFeatureSetService
     */
    @Mock
    IFeatureSetService mIFeatureSetService;

    /**
     * Instance of SQLiteDatabase
     */
    @Mock
    SQLiteDatabase mDatabase;

    /**
     * instance of Timer
     */
    @Mock
    Timer mCloudDataTimer;

    /**
     * instance of PersonalAccountProviderManager
     */
    @Mock
    PersonalAccountProviderManager mP;

    /**
     * instance of Resources
     */
    @Mock
    Resources mResources;

    /**
     * instance of InputStream
     */
    @Mock
    InputStream inputStream;

    /**
     * instance of Element
     */
    @Mock
    private Element element;

    /**
     * instance of ResolveInfo
     */
    @Mock
    ResolveInfo resolveInfo;

    /**
     * instance of SharedPreferences
     */
    @Mock
    private SharedPreferences.Editor mMockEditor;

    /**
     * instance of PersonalAccountCpuCommManager
     */
    @Mock
    PersonalAccountCpuCommManager personalAccountCpuCommManager;

    /**
     * instance of SharedPreferences
     */
    @Mock
    SharedPreferences getmSharedPreferences;

    /**
     * instance of StatusBarSupport
     */
    @Mock
    StatusBarSupport statusBarSupport;

    /**
     * instance of SharedPreferences
     */
    @Mock
    SharedPreferences.Editor editor;

    /**
     * instance of Intent
     */
    @Mock
    Intent intent;

    /**
     * instance of PackageManager
     */
    @Mock
    PackageManager packageManager;

    /**
     * instance of DriverDistractionManager
     */
    @Mock
    DriverDistractionManager.IDriverDistractionListener mListner;

    /**
     * instance of ResolveInfo
     */
    @Mock
    List<ResolveInfo> matches;

    /**
     * instance of PersonalAccountTimerHandler
     */
    @Mock
    PersonalAccountTimerHandler personalAccountTimerHandler;

    /**
     * instance of mActiveAccountHistory
     */
    @Mock
    LinkedList<Integer> mActiveAccountHistory;

    /**
     * Instance of PersonalAccountManager
     */
    @InjectMocks
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance of IPersonalAccountListener
     */
    @Mock
    private IPersonalAccountListener iPersonalAccountListener;

    /**
     * Instance of IPersonalAccountCloudListener
     */
    @Mock
    private IPersonalAccountCloudListener iPersonalAccountCloudListener;

    /**
     * Instance of IPersonalAccountConnectedProfileListener
     */
    @Mock
    private IPersonalAccountConnectedProfileListener iPersonalAccountConnectedProfileListener;

    /**
     * Instance of PersonalAccountDatabase
     */
    @Mock
    private PersonalAccountDatabase mPersonalAccountDatabase;

    /**
     * Instance of PersonalAccountVehicleConfigManager
     */
    @Mock
    private PersonalAccountVehicleConfigManager mPersonalAccountVehicleConfigManager;

    /**
     * Instance of SharedPreferences
     */
    @Mock
    private SharedPreferences mSharedPreferences;

    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of PersonalAccountData
     */
    @Mock
    List<PersonalAccountData> mPersonalAccountDataList;

    /**
     * Instance of DriverDistractionManager
     */
    @Mock
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of DriverDistractionManager
     */
    @Mock
    private DriverDistractionManager mDriverDistractionManagers;

    /**
     * Instance of PersonalAccountAudioModeManager
     */
    @Mock
    private PersonalAccountAudioModeManager mPersonalAccountAudioModeManager;

    /**
     * Instance of IPersonalAccountBroadcastInterface
     */
    @Mock
    private IPersonalAccountBroadcastInterface mIpersonalAccountBroadcastInterface;

    /**
     * Instance of IPersonalAccountVehicleListener
     */
    @Mock
    private IPersonalAccountVehicleListener mIPersonalAccountVehicleListener;

    /**
     * Instance of PersonalAccountVehicleConfigManager
     */
    @Mock
    PersonalAccountVehicleConfigManager getmPersonalAccountVehicleConfigManager;
    /**
     * Instance of PersonalAccountData
     */
    @Mock
    PersonalAccountData mPersonalAccountData;

    /**
     * Instance of IPersonalAccountListener
     */
    @Mock
    IPersonalAccountListener mIPersonalAccountListener;

    /**
     * Instance of ContentResolver
     */
    @Mock
    ContentResolver contentResolver;

    /**
     * Instance of ExternalInputKeyServiceManager
     */
    @Mock
    ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Instance of VCByte
     */
    @Mock
    VCByte vcByte;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility logUtility;

    public PersonalAccountManagerTest() throws NoSuchFieldException {
    }

    /**
     * @brief Method to initialize all objects. It run before the test begins.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(PersonalAccountCpuCommManager.class);
        PowerMockito.mockStatic(PersonalAccountDatabase.class);
        PowerMockito.mockStatic(PersonalAccountProviderManager.class);
        PowerMockito.mockStatic(PersonalAccountData.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(IPersonalAccountListener.class);
        PowerMockito.mockStatic(IPersonalAccountCloudListener.class);
        PowerMockito.mockStatic(IPersonalAccountConnectedProfileListener.class);
        PowerMockito.mockStatic(VCByte.class);
        PowerMockito.mockStatic(PersonalAccountVehicleConfigManager.class);
        PowerMockito.mockStatic(PersonalAccountPreference.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.when(DriverDistractionManager.getInstance()).thenReturn(mDriverDistractionManagers);
        PowerMockito.mockStatic(PersonalAccountTimerHandler.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mvehicleConfigManager);
        PowerMockito.when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mExternalInputKeyServiceManager);
        PowerMockito.when(PersonalAccountDatabase.getDatabaseInstance(mContext)).thenReturn(mPersonalAccountDatabase);
        PowerMockito.when(PersonalAccountCpuCommManager.getInstance()).thenReturn(personalAccountCpuCommManager);
        when(mContext.getResources()).thenReturn(mResources);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.createAccountForVehicleModel(anyInt(), any())).thenReturn(DATA_VALUE_ONE);
        when(StatusBarSupport.getInstance(mContext)).thenReturn(statusBarSupport);
        when(mPersonalAccountData.getPopUpSize()).thenReturn(DATA_VALUE_ONE);
        PowerMockito.mockStatic(PersonalAccountVehicleConfigManager.class);
        Field field = PersonalAccountManager.class.getDeclaredField("sLogUtility");
        field.setAccessible(true);
        field.set(PersonalAccountManager.class, logUtility);
        when(PersonalAccountVehicleConfigManager.getInstance()).thenReturn(mPersonalAccountVehicleConfigManager);
        PowerMockito.when(mPersonalAccountVehicleConfigManager
                .getVehicleModelString()).thenReturn(PersonalAccountConstants.VehicleModel.G_CHEROKEE);
        CountDownTimer countDownTimer = mock(CountDownTimer.class);
        when(PersonalAccountProviderManager.getInstance()).thenReturn(mP);
        whenNew(CountDownTimer.class).withAnyArguments().thenReturn(countDownTimer);
        VCByte vcByte = Mockito.mock(VCByte.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        mPersonalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);

    }

    /**
     * @brief Method to test getAccountManagerInstance
     */
    @Test
    public void test_getInstance() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        Assert.assertNotNull(mPersonalAccountManager);
    }

    /**
     * @brief Method to test setOnCreate
     */
    @Test
    public void test_setOnCreate() throws Exception {
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, null);
        mPersonalAccountManager.setOnCreate(mContext);
        Assert.assertNotNull(mSharedPreferences);
        Assert.assertNotNull(mPersonalAccountDatabase);
    }

    /**
     * @brief Method to test saveActiveAccount
     */

    @Test
    public void test_saveActiveAccount_else() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test onTick
     */
    @Test
    public void test_Countdowntimer_onTick_notNull() throws NoSuchFieldException, IllegalAccessException {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(sharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mCountDownTimer");
        field.setAccessible(true);
        Object obj = field.get(mPersonalAccountManager);
        Method privateMethod = null;
        try {
            privateMethod = obj.getClass().getDeclaredMethod("onTick", long.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(obj, PROFILE_SWITCH_DELAY);
        } catch (Exception ex) {
        }
    }

    /**
     * @brief Method to test onTick
     */
    @Test
    public void test_Countdowntimer_onTick_Null() throws Exception {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(null);
        when(mSharedPreferences.edit()).thenReturn(null);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mCountDownTimer");
        field.setAccessible(true);
        Object obj = field.get(mPersonalAccountManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onTick", long.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, PROFILE_SWITCH_DELAY);
    }

    /**
     * @brief Method to test onFinish
     */
    @Test
    public void test_Countdowntimer_onFinish_notNull() throws Exception {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mCountDownTimer");
        field.setAccessible(true);
        Object obj = field.get(mPersonalAccountManager);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onFinish");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }


    /**
     * @brief Method to test registerCallback with not null
     */
    @Test
    public void test_registerCallback_notNull() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.registerCallback(iPersonalAccountListener);
    }

    /**
     * @brief Method to test registerCallback with null
     */
    @Test
    public void test_registerCallback_null() {
        mPersonalAccountManager.registerCallback(null);
    }

    /**
     * @brief Method to test unRegisterCallback with not null
     */
    @Test
    public void test_unregisterCallback_notNull() {
        mPersonalAccountManager.unRegisterCallback(iPersonalAccountListener);
    }

    /**
     * @brief Method to test unRegisterCallback with null
     */
    @Test
    public void test_unregisterCallback_null() {
        mPersonalAccountManager.unRegisterCallback(null);
    }

    /**
     * @brief Method to test getAllAccounts
     */
    @Test
    public void test_getAllAccounts() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);

        Field fs = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        fs.setAccessible(true);
        fs.set(mPersonalAccountManager, mSharedPreferences);

        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();

        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        PersonalAccountData personalAccountDatas = new PersonalAccountData();
        personalAccountDatas.setId(DATA_VALUE_TWO);
        personalAccountDatas.setName("driver");
        personalAccountDatas.setMemorySeat(DATA_VALUE_TWO);
        personalAccountDatas.setPopUpSize(DATA_VALUE_ONE);
        personalAccountDatas.setSelected(DATA_VALUE_ONE);
        personalAccountDatas.setAccountStatus(DATA_VALUE_ZERO);

        personalAccountDataList.add(personalAccountData);
        personalAccountDataList.add(personalAccountDatas);

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAllAccounts()).thenReturn(personalAccountDataList);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        PowerMockito.when(mSharedPreferences.getInt(anyString(), anyInt())).thenReturn(DATA_VALUE_ONE);

        mPersonalAccountManager.getAllAccounts();

    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test add account with not null and keep current preferences
     */
    @Test
    public void test_addAccount_notNull_keepCurrent() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);

        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("img_1");
        personalAvatarData.setSecondResourceId("");
        personalAccountData.setAvatarData(personalAvatarData);
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountAvatarData(DATA_VALUE_ONE)).thenReturn(personalAvatarData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase.addAccount(personalAccountData)).thenReturn(DATA_VALUE_TWO);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ONE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        Field mPersonalAccountDatabaseInstance = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance.setAccessible(true);
        mPersonalAccountDatabaseInstance.set(mPersonalAccountManager, mock(PersonalAccountDatabase.class));
        PersonalAccountDatabase personalAccountDatabase = mock(PersonalAccountDatabase.class);
        when(personalAccountDatabase.getAccountData(anyInt())).thenReturn(mock(PersonalAccountData.class));

        Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        mContext.setAccessible(true);
        mContext.set(mPersonalAccountManager, mock(Context.class));
        mPersonalAccountManager.addAccount("driver", DATA_VALUE_ONE, INVALID_DATA_VALUE);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test add account with null and keep current preference
     */
    @Test
    public void test_addAccount_null_keepCurrent() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("img_1");
        personalAvatarData.setSecondResourceId("");
        personalAccountData.setAvatarData(null);
        when(mPersonalAccountDatabase.getAccountAvatarData(DATA_VALUE_ONE)).thenReturn(personalAvatarData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase.addAccount(personalAccountData)).thenReturn(DATA_VALUE_TWO);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        mContext.setAccessible(true);
        mContext.set(mPersonalAccountManager, mock(Context.class));

        mPersonalAccountManager.addAccount("driver", DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test add account with null and default preference
     */
    @Test
    public void test_addAccount_notNull_defaultPreference() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        Field mPersonalAccountDatabaseInstance = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance.setAccessible(true);
        mPersonalAccountDatabaseInstance.set(mPersonalAccountManager, mock(PersonalAccountDatabase.class));
        PersonalAccountDatabase personalAccountDatabase = mock(PersonalAccountDatabase.class);
        when(personalAccountDatabase.getAccountData(anyInt())).thenReturn(mock(PersonalAccountData.class));

        Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        mContext.setAccessible(true);
        mContext.set(mPersonalAccountManager, mock(Context.class));

        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        mPersonalAccountManager.addAccount("driver", DATA_VALUE_ONE, DATA_VALUE_ZERO);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test add accounts with not null
     */
    @Test
    public void test_addAccounts_notNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);

        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("img_1");
        personalAvatarData.setSecondResourceId("");
        personalAccountData.setAvatarData(personalAvatarData);
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountAvatarData(DATA_VALUE_ONE)).thenReturn(personalAvatarData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase.addAccount(personalAccountData)).thenReturn(DATA_VALUE_TWO);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        mPersonalAccountManager.addAccounts("driver", DATA_VALUE_ONE, DATA_VALUE_ZERO);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test add accounts with not null
     */
    @Test
    public void test_addKeepCurrentRestoreDefaultDetails_notNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            mPersonalAccountManager.addKeepCurrentRestoreDefaultDetails(DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test addKeepCurrentRestoreDefaultDetails
     */
    @Test
    public void test_addKeepCurrentRestoreDefaultDetails_notNulls() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            mPersonalAccountManager.addKeepCurrentRestoreDefaultDetails(DATA_VALUE_ONE, DATA_VALUE_ZERO);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test sendMemorySeatActivationRequestToVcpu
     */
    @Test
    public void test_sendMemorySeatActivationRequestToVcpu() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("sendMemorySeatActivationRequestToVcpu", int.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test saveActiveAccount
     */
    @Test
    public void test_saveActiveAccount() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getPersonalAccountActiveData.
     */
    @Test
    public void test_getPersonalAccountActiveData() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {


        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("getPersonalAccountActiveData");
        privateMethod.setAccessible(true);


    }

    /**
     * @brief Method to test sendMemorySeatActivationRequestToVcpu
     */
    @Test
    public void test_Processhandler() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("processTimeHandler", int.class);
        privateMethod.setAccessible(true);

        Field mPersonalAccountTimerHandler = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountTimerHandler");
        mPersonalAccountTimerHandler.setAccessible(true);
        mPersonalAccountTimerHandler.set(mPersonalAccountManager, mock(PersonalAccountTimerHandler.class));

        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setHardKeyMemorySeatToAccount
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        when(mPersonalAccountDatabase.getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getId()).thenReturn(DATA_VALUE_ONE);
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);


        when(dbInstance.getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getId()).thenReturn(DB_FAILURE);

        mPersonalAccountManager.setHardKeyMemorySeatToAccount(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setHardKeyMemorySeatToAccount
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount_else() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mPersonalAccountDatabase.getAccountDataByMemorySeat(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getId()).thenReturn(DATA_VALUE_TWO);
        when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_ONE)).thenReturn(DATA_VALUE_ONE);
        when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ONE);
        mPersonalAccountManager.setHardKeyMemorySeatToAccount(DATA_VALUE_ONE, DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test createWlVehicleDefaultAccountsToDb
     */
    @Test
    public void test_createWlVehicleDefaultAccountsToDb() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ZERO);
            mActiveHistory.push(DATA_VALUE_ONE);
            Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, mActiveHistory);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            personalAccountData.setMemorySeat(DATA_VALUE_ONE);
            personalAccountData.setAccountStatus(DATA_VALUE_ONE);
            personalAccountData.setSelected(DATA_VALUE_ONE);
            personalAccountData.setName("Driver");
            personalAccountData.setPopUpSize(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase.getAccountData(anyInt())).thenReturn(personalAccountData);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            List<PersonalAccountData> mPersonalAccountDataList = new ArrayList<>();
            mPersonalAccountDataList.add(personalAccountData);
            when(mPersonalAccountDatabase.getAllAccounts()).thenReturn(mPersonalAccountDataList);
            when(dbInstance.getAllAccounts()).thenReturn(mPersonalAccountDataList);

            Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
            privateMethods.setAccessible(true);

            privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test createWlVehicleDefaultAccountsToDb two
     */
    @Test
    public void test_createWlVehicleDefaultAccountsToDb_two() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ZERO);
            mActiveHistory.push(DATA_VALUE_ONE);
            Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, mActiveHistory);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_TWO);
            personalAccountData.setMemorySeat(DATA_VALUE_TWO);
            personalAccountData.setAccountStatus(DATA_VALUE_ONE);
            personalAccountData.setSelected(DATA_VALUE_ONE);
            personalAccountData.setName("Driver");
            personalAccountData.setPopUpSize(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase.getAccountData(anyInt())).thenReturn(personalAccountData);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            List<PersonalAccountData> mPersonalAccountDataList = new ArrayList<>();
            mPersonalAccountDataList.add(personalAccountData);
            when(mPersonalAccountDatabase.getAllAccounts()).thenReturn(mPersonalAccountDataList);
            when(dbInstance.getAllAccounts()).thenReturn(mPersonalAccountDataList);

            Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
            privateMethods.setAccessible(true);

            privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test createWlVehicleDefaultAccountsToDb
     */
    @Test
    public void test_createWlVehicleDefaultAccountsToDbTWO() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
            privateMethod.setAccessible(true);
            when(mPersonalAccountDatabase.getAllAccounts()).thenReturn(mPersonalAccountDataList);
            when(mPersonalAccountDataList.get(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ZERO);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test createDefaultAccountForAllVehicles
     */
    @Test
    public void test_createWlVehicleDefaultAccountsToDbs() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ZERO);
            mActiveHistory.push(DATA_VALUE_ONE);
            Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, mActiveHistory);

            LinkedList<Integer> mActiveHistorys = new LinkedList<>();
            mActiveHistorys.push(DATA_VALUE_ONE);
            mActiveHistorys.push(DATA_VALUE_TWO);
            Field fieldss = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fieldss.setAccessible(true);
            fieldss.set(mPersonalAccountManager, mActiveHistorys);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            Method privateMethod1 = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
            privateMethod1.setAccessible(true);

            privateMethod1.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test createDefaultAccountForAllVehicles
     */
    @Test
    public void test_createWlVehicleDefaultAccountsToDbsfive() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
            privateMethod.setAccessible(true);
            when(mPersonalAccountDatabase.getAllAccounts()).thenReturn(mPersonalAccountDataList);
            when(mPersonalAccountDataList.get(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ZERO);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_FIVE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test createDefaultAccountForAllVehicles
     */
    @Test
    public void test_createDefaultAccountForAllVehicles() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("createDefaultAccountForAllVehicles", int.class, String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        when(mPersonalAccountDatabase.getAllAccounts()).thenReturn(mPersonalAccountDataList);
        when(mPersonalAccountDataList.get(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ZERO);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, "", DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test createDefaultAccountForAllVehicles
     */
    @Test
    public void test_createDefaultAccountForAllVehicless() throws Exception {

        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(sharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);

        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, PROFILE_6);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_SIX);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setName(DEFAULT_ACCOUNT_NAME);
        personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
        personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
        personalAccountData.setSelected(SELECTED_TRUE);
        personalAccountData.setAccountStatus(PersonalAccountConstants.VALET_ACCOUNT);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.addAccount(any())).thenReturn(DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("createDefaultAccountForAllVehicles", int.class, String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        when(mPersonalAccountDatabase.getAllAccounts()).thenReturn(mPersonalAccountDataList);
        when(mPersonalAccountDataList.get(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ZERO);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, "", DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test deleteWhenMemorySeatIsNotPresent
     */
    @Test
    public void test_deleteWhenMemorySeatIsNotPresent() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(sharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);

        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, PROFILE_6);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_SIX);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setName(DEFAULT_ACCOUNT_NAME);
        personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
        personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
        personalAccountData.setSelected(SELECTED_TRUE);
        personalAccountData.setAccountStatus(PersonalAccountConstants.VALET_ACCOUNT);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.deleteAccount(anyInt())).thenReturn(DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("deleteWhenMemorySeatIsNotPresent", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test preExecuteCreateDefaultAccount
     */
    @Test
    public void test_preExecuteCreateDefaultAccountnull() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.accountCount()).thenReturn(DATA_VALUE_ZERO);
        Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
        privateMethods.setAccessible(true);
        privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("preExecuteCreateDefaultAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test preExecuteCreateDefaultAccount memseat
     */
    @Test
    public void test_preExecuteCreateDefaultAccountmemseat() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.accountCount()).thenReturn(DATA_VALUE_ONE);
        Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
        privateMethods.setAccessible(true);
        privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("preExecuteCreateDefaultAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test preExecuteCreateDefaultAccount
     */
    @Test
    public void test_preExecuteCreateDefaultAccount() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.accountCount()).thenReturn(DATA_VALUE_ZERO);
        Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
        privateMethods.setAccessible(true);
        privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("preExecuteCreateDefaultAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test preExecuteCreateDefaultAccount
     */
    @Test
    public void test_preExecuteCreateDefaultAccountOne() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.accountCount()).thenReturn(DATA_VALUE_ONE);
        Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
        privateMethods.setAccessible(true);
        privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("preExecuteCreateDefaultAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test createWlVehicleDefaultAccountsToDb
     */
    @Test
    public void test_preExecuteCreateDefaultAccountone() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.accountCount()).thenReturn(DATA_VALUE_FIVE);
        Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
        privateMethods.setAccessible(true);
        privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("preExecuteCreateDefaultAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }


    /**
     * @brief Method to test createWlVehicleDefaultAccountsToDb
     */
    @Test
    public void test_preExecuteCreateDefaultAccountoneelse() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.accountCount()).thenReturn(INVALID_DATA_VALUE);
        Method privateMethods = PersonalAccountManager.class.getDeclaredMethod("createWlVehicleDefaultAccountsToDb", int.class, int.class);
        privateMethods.setAccessible(true);
        privateMethods.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("preExecuteCreateDefaultAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test removeAccountHistory
     */
    @Test
    public void test_removeAccountHistory() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("removeAccountHistory", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test broadcastCallback
     */
    @Test
    public void test_broadcastCallback() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {


        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("broadcastCallback", int.class, Bundle.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, new Bundle());
    }

    /**
     * @brief Method to test addMemorySeatIdToPreference
     */
    @Test
    public void test_addMemorySeatIdToPreference() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {


        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("addMemorySeatIdToPreference", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test addMemorySeatIdToPreference
     */
    @Test
    public void test_addMemorySeatIdToPreferenceTWO() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {


        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("addMemorySeatIdToPreference", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test addMemorySeatIdToPreference
     */
    @Test
    public void test_addMemorySeatIdToPreferenceTHREE() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {


        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("addMemorySeatIdToPreference", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_THREE, DATA_VALUE_ONE);
    }


    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test delete account with not null and toro model
     */
    @Test
    public void test_deleteAccount_notNull_toro() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getVehicleModel()).thenReturn(DATA_VALUE_FIFTYTHREE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        mPersonalAccountManager.deleteAccount(DATA_VALUE_ONE);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test delete account with not null and non toro model
     */
    @Test
    public void test_deleteAccount_notNull_nonToro() throws NoSuchFieldException, IllegalAccessException {

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getVehicleModel()).thenReturn(DATA_VALUE_HUNDREDTWELVE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        mPersonalAccountManager.deleteAccount(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test delete account with null
     */
    @Test
    public void test_deleteAccount_null() throws NoSuchFieldException, IllegalAccessException {

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        mPersonalAccountManager.deleteAccount(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test getAvailableMemorySeatCount
     */
    @Test
    public void test_getAvailableMemorySeatCount() throws NoSuchFieldException, IllegalAccessException {

        Field mPersonalAccountDatabaseInstance = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance.setAccessible(true);
        mPersonalAccountDatabaseInstance.set(mPersonalAccountManager, mock(PersonalAccountDatabase.class));

        mPersonalAccountManager.getAvailableMemorySeatCount();
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test setActiveAccount
     */
    @Test
    public void test_setActiveAccount() throws NoSuchFieldException, IllegalAccessException {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
            when(mSharedPreferences.edit()).thenReturn(editor);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            mPersonalAccountManager.setActiveAccount(DATA_VALUE_ONE, false, false);
        } catch (Exception e) {

        }
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test getAccountData with not null
     */
    @Test
    public void test_getAccountData_notNull() throws NoSuchFieldException, IllegalAccessException {
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("driver");
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        mPersonalAccountManager.getAccountData(DATA_VALUE_ONE);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test getAccountData with null
     */
    @Test
    public void test_getAccountData_null() throws NoSuchFieldException, IllegalAccessException {
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("driver");
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(null);
        mPersonalAccountManager.getAccountData(DATA_VALUE_ONE);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to getActiveAccount with not null
     */
    @Test
    public void test_getActiveAccount_notNull() throws NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);

        mPersonalAccountManager.getActiveAccount();
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Methot to test getActiveAccount with null
     */
    @Test
    public void test_getActiveAccount_null() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        mPersonalAccountManager.getActiveAccount();
    }

    /**
     * @brief Method to test getAvailableAvatars
     */
    @Test
    public void test_getAvailableAvatars() {
        mPersonalAccountManager.getAvailableAvatars();
    }

    /**
     * @brief Method to test setAccountAvatar
     */
    @Test
    public void test_setAccountAvatar() {
        mPersonalAccountManager.setAccountAvatar(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setAccountMemorySeat
     */
    @Test
    public void test_setAccountMemorySeat() {
        when(mPersonalAccountDatabase
                .getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ZERO, DATA_VALUE_ONE)).thenReturn(DATA_VALUE_ONE);
        mPersonalAccountManager.setAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test setAccountName
     */
    @Test
    public void test_setAccountName() {
        when(mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE)).thenReturn(mSharedPreferences);
        mPersonalAccountManager.setAccountName(DATA_VALUE_ONE, "Driver 1");
    }

    /**
     * @brief Method to test setAccountPopupSize
     */
    @Test
    public void test_setAccountPopupSize() {
        mPersonalAccountManager.setAccountPopupSize(DATA_VALUE_ONE, DATA_VALUE_TWO, true);
    }

    /**
     * @brief Method to test handlemessage on onTuneKnobBrowseEnter.
     */
    @Test
    public void test_setAccountPopupSizeone() throws Exception {
        Field field = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.setPopupSize(DATA_VALUE_ONE, DATA_VALUE_ONE)).thenReturn(DATA_VALUE_ONE);
        mPersonalAccountManager.setAccountPopupSize(DATA_VALUE_ONE, DATA_VALUE_ONE, true);
    }


    /**
     * @brief method to test setAccountName() success.
     */
    @Test
    public void test_setAccountName_Success() throws NoSuchFieldException,
            IllegalAccessException {

        Field field = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.setAccountName(DATA_VALUE_ONE, "Driver1"))
                .thenReturn(DATA_VALUE_ONE);
        mPersonalAccountDatabase.setAccountName(DATA_VALUE_ONE, "Driver1");
    }

    /**
     * @brief method to test setAccountName() failure.
     */
    @Test
    public void test_setAccountName_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountManager.getClass()
                .getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.setAccountName(DATA_VALUE_ONE, "Driver1"))
                .thenReturn(DATA_VALUE_ZERO);
        mPersonalAccountDatabase.setAccountName(DATA_VALUE_ONE, "Driver1");
    }

    /**
     * @brief Method to test setAccountOrder
     */
    @Test
    public void test_setAccountOrder() {
        List<String> accountOrderList = new ArrayList<>();
        accountOrderList.add("1");
        accountOrderList.add("2");
        mPersonalAccountManager.setAccountOrder(accountOrderList);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test switchToLastActiveAccount
     */
    @Test
    public void test_switchToLastActiveAccount() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.switchToLastActiveAccount();
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test switchToLastActiveAccount with not null
     */
    @Test
    public void test_switchToLastActiveAccount_notNull() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("img_1");
        personalAvatarData.setSecondResourceId("");
        personalAccountData.setAvatarData(null);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        mPersonalAccountManager.switchToLastActiveAccount();
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test getDriverDistractionState with not null
     */
    @Test
    public void test_getDriverDistractionState_notNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDriverDistractionManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mDriverDistractionManager);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance().getCountryCode()).thenReturn(COUNTRY_CODE_HONG_KONG);

        mPersonalAccountManager.getDriverDistractionState();
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Methdod to test getDriverDistraction with null
     */
    @Test
    public void test_getDriverDistractionState_null() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDriverDistractionManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        mPersonalAccountManager.getDriverDistractionState();
    }

    /**
     * @brief Method to test notifyProfilePropertyChange
     */
    @Test
    public void test_notifyProfilePropertyChange() {
        mPersonalAccountManager.notifyProfilePropertyChange(DATA_VALUE_ONE, DATA_VALUE_TWO, DATA_VALUE_THREE);
    }

    /**
     * @brief Method to test playBonkTone
     */
    @Test
    public void test_playBonkTone() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountAudioModeManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountAudioModeManager);
        mPersonalAccountManager.playBonkTone();
    }

    /**
     * @brief Method to test playBonkTone
     */
    @Test
    public void test_playKeyPressTone() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountAudioModeManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountAudioModeManager);
        mPersonalAccountManager.playKeyPressTone();
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void test_getVehicleModel() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getVehicleModel()).thenReturn(DATA_VALUE_FIFTYTHREE);
        mPersonalAccountManager.getVehicleModel();
    }

    /**
     * @brief Method to test initialiseExternalInputKeyManager
     */
    @Test
    public void test_initialiseExternalInputKeyManager() {
        mPersonalAccountManager.initialiseExternalInputKeyManager();

    }

    /**
     * @brief Method to test notifyRestrictionStateChanged
     */
    @Test
    public void test_notifyRestrictionStateChanged() {
        mPersonalAccountManager.notifyRestrictionStateChanged(DATA_VALUE_ZERO, DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test notifyRestrictionStateChanged success
     */
    @Test
    public void test_notifyRestrictionStateChanged_success() {
        mPersonalAccountManager.notifyRestrictionStateChanged(PersonalAccountConstants.JudgmentType.TYPE_4,
                PersonalAccountConstants.JudgmentState.RESTRICTED);
    }

    /**
     * @brief Method to test setBroadcastListener
     */
    @Test
    public void test_setBroadcastListener() {
        mPersonalAccountManager.setBroadcastListener(mIpersonalAccountBroadcastInterface);
    }

    /**
     * @brief Method to test init
     */
    @Test
    public void test_init() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        when(mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE)).thenReturn(getmSharedPreferences);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.queryBroadcastReceivers(intent, DATA_VALUE_ZERO)).thenReturn(matches);
        List rMatches = new ArrayList<>();
        when(matches.iterator()).thenReturn(rMatches.iterator());
        mPersonalAccountManager.sendBroadcastIntent(mContext, intent);
        when(getmPersonalAccountVehicleConfigManager.getCountryCode()).thenReturn(DATA_VALUE_ZERO);
        try {
            mPersonalAccountManager.init(mContext);

        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test init - Valet mode not active
     */
    @Test
    public void test_init_valetModeNotActive() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE)).thenReturn(getmSharedPreferences);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.queryBroadcastReceivers(intent, DATA_VALUE_ZERO)).thenReturn(matches);
        List rMatches = new ArrayList<>();
        when(matches.iterator()).thenReturn(rMatches.iterator());
        mPersonalAccountManager.sendBroadcastIntent(mContext, intent);
        when(getmPersonalAccountVehicleConfigManager.getCountryCode()).thenReturn(DATA_VALUE_ZERO);
        when(getmSharedPreferences.getBoolean("profile_switch_status", true)).thenReturn(true);
        when(mPersonalAccountManager.valetModeStatus());
        try {
            mPersonalAccountManager.init(mContext);

        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test init - valet mode active
     */
    @Test
    public void test_init_valetModeActive() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {

            when(mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE)).thenReturn(getmSharedPreferences);
            when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
            when(mContext.getPackageManager()).thenReturn(packageManager);
            when(packageManager.queryBroadcastReceivers(intent, DATA_VALUE_ZERO)).thenReturn(matches);
            List rMatches = new ArrayList<>();
            when(matches.iterator()).thenReturn(rMatches.iterator());
            mPersonalAccountManager.sendBroadcastIntent(mContext, intent);
            when(getmPersonalAccountVehicleConfigManager.getCountryCode()).thenReturn(DATA_VALUE_ZERO);
            when(getmSharedPreferences.getBoolean("profile_switch_status", true)).thenReturn(true);
            when(getmSharedPreferences.getInt(PersonalAccountServiceConstants.VALET_MODE_STATUS,
                    PersonalAccountServiceConstants.VALET_MODE_STATUS_DEF_VALUE));
            mPersonalAccountManager.init(mContext);

        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test init - Default case
     */
    @Test
    public void test_init_valetModeDefault() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE)).thenReturn(getmSharedPreferences);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.queryBroadcastReceivers(intent, DATA_VALUE_ZERO)).thenReturn(matches);
        List rMatches = new ArrayList<>();
        when(matches.iterator()).thenReturn(rMatches.iterator());
        mPersonalAccountManager.sendBroadcastIntent(mContext, intent);
        when(getmPersonalAccountVehicleConfigManager.getCountryCode()).thenReturn(DATA_VALUE_ZERO);
        when(getmSharedPreferences.getBoolean("profile_switch_status", true)).thenReturn(true);
        when(getmSharedPreferences.getInt(PersonalAccountServiceConstants.VALET_MODE_STATUS,
                PersonalAccountServiceConstants.VALET_MODE_STATUS_DEF_VALUE)).thenReturn(DATA_VALUE_TWO);
        try {
            mPersonalAccountManager.init(mContext);

        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test readLanguageSetFromXml
     */
    @Test
    public void test_readXML() throws Exception {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("readLanguageSetFromXml", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_THREE);

    }

    /**
     * @brief Method to test readLanguageSetFromXml
     */
    @Test
    public void test_readXML_Exc() {
        try {
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("readLanguageSetFromXml", int.class, int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test sendDefaultLanguages
     */
    @Test
    public void test_sendDefaultLanguages_one() {
        try {
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mCurrentTextLanguageSet");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_ONE);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("sendDefaultLanguages",
                    String.class, String.class, String.class, String.class, String.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, null, null, null, null, null);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test sendDefaultLanguages.
     */
    @Test
    public void test_sendDefaultLanguages() {
        try {

            Field field = mPersonalAccountManager.getClass().getDeclaredField("mCurrentTextLanguageSet");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_TWO);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("sendDefaultLanguages",
                    String.class, String.class, String.class, String.class, String.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, null, null, null, null, null);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test sendDefaultLanguages.
     */
    @Test
    public void test_sendDefaultLanguages_pnet() {
        try {
            PowerMockito.when(PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(true);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("sendDefaultLanguages",
                    String.class, String.class, String.class, String.class, String.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, "1", "1", "1", "1", "1");
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test getLanguageSet
     */
    @Test
    public void test_getLanguageSet() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountPreference = null;
        Field mPersonalAccountPreferenceField = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountPreference");
        mPersonalAccountPreferenceField.setAccessible(true);
        mPersonalAccountPreferenceField.set(mPersonalAccountManager, mPersonalAccountPreference);
        Method languageSet = PersonalAccountManager.class.getDeclaredMethod("getLanguageSet");
        languageSet.setAccessible(true);
        languageSet.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test getLanguageSet
     */
    @Test
    public void test_getLanguageSet_fail() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountPreference = null;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        Field mPersonalAccountPreferenceField = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountPreference");
        mPersonalAccountPreferenceField.setAccessible(true);
        mPersonalAccountPreferenceField.set(mPersonalAccountManager, mPersonalAccountPreference);
        Method languageSet = PersonalAccountManager.class.getDeclaredMethod("getLanguageSet");
        languageSet.setAccessible(true);
        languageSet.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test checkForProxiChange
     */
    @Test
    public void test_checkForProxiChange() throws Exception {
        vcByte.value = DATA_VALUE_ZERO;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        Field mPersonalAccountPreferenceField = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountPreference");
        mPersonalAccountPreferenceField.setAccessible(true);
        mPersonalAccountPreferenceField.set(mPersonalAccountManager, mPersonalAccountPreference);
        Method languageSet = PersonalAccountManager.class.getDeclaredMethod("checkForProxiChange");
        languageSet.setAccessible(true);

        Field mVehicleConfigManager = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        mVehicleConfigManager.setAccessible(true);
        mVehicleConfigManager.set(mPersonalAccountManager, mock(PersonalAccountVehicleConfigManager.class));

        languageSet.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test checkForProxiChange
     */
    @Test
    public void test_checkForProxiChange_ClearLangSetting() throws Exception {
        vcByte.value = DATA_VALUE_ZERO;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getCountryCode()).thenReturn(DATA_VALUE_ONE);
        Field mPersonalAccountPreferenceField = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountPreference");
        mPersonalAccountPreferenceField.setAccessible(true);
        mPersonalAccountPreferenceField.set(mPersonalAccountManager, mPersonalAccountPreference);
        Method languageSet = PersonalAccountManager.class.getDeclaredMethod("checkForProxiChange");
        languageSet.setAccessible(true);
        languageSet.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test checkForProxiChange
     */
    @Test
    public void test_checkForProxiChange_fail() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountPreference = null;
        Field mPersonalAccountPreferenceField = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountPreference");
        mPersonalAccountPreferenceField.setAccessible(true);
        mPersonalAccountPreferenceField.set(mPersonalAccountManager, mPersonalAccountPreference);
        Method languageSet = PersonalAccountManager.class.getDeclaredMethod("checkForProxiChange");
        languageSet.setAccessible(true);
        languageSet.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test clearLanguageSetting.
     */
    @Test
    public void test_clearLanguageSetting_fail() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountDatabase = null;
        Field mPersonalAccountPreferenceField = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountPreferenceField.setAccessible(true);
        mPersonalAccountPreferenceField.set(mPersonalAccountManager, mPersonalAccountDatabase);
        Method languageSet = PersonalAccountManager.class.getDeclaredMethod("clearLanguageSetting");
        languageSet.setAccessible(true);
        languageSet.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test getCountryCode
     */
    @Test
    public void test_getCountryCode_fail() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountVehicleConfigManager = null;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        mPersonalAccountManager.getCountryCode();
    }

    /**
     * @brief Method to test getDefaultLanguages
     */
    @Test
    public void test_getDefaultLanguages() {
        try {
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("getDefaultLanguages", String.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, "languageSetValue");
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test createAccountForWlVehicles
     */
    @Test
    public void test_createAccountForWlVehicles() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        Field mPersonalAccountDatabaseInstance = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance.setAccessible(true);
        mPersonalAccountDatabaseInstance.set(mPersonalAccountManager, mPersonalAccountDatabase);
        Field mVehicleConfigManager = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        mVehicleConfigManager.setAccessible(true);
        mVehicleConfigManager.set(mPersonalAccountManager, mock(PersonalAccountVehicleConfigManager.class));
        mPersonalAccountManager.createAccountForWlVehicles();
    }

    /**
     * @brief Method to test createAccountForWlVehicles
     */
    @Test
    public void test_createAccountForWlVehicles_else() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        Field mPersonalAccountDatabaseInstance = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance.setAccessible(true);
        mPersonalAccountDatabaseInstance.set(mPersonalAccountManager, mock(PersonalAccountDatabase.class));
        mPersonalAccountManager.createAccountForWlVehicles();
    }

    /**
     * @brief Method to test createAccountForWlVehicles for Vehicle model CHEROKEE
     */
    @Test
    public void test_createAccountForWlVehicles_CHEROKEE() {
        when(mPersonalAccountDatabase.createAccountForVehicleModel(DATA_VALUE_TWO, new ArrayList<>())).thenReturn(DATA_VALUE_ONE);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);
        mPersonalAccountManager.createAccountForWlVehicles();
    }

    /**
     * @brief Method to test memorySeatUpdateProcessForMemorySeatNumbers
     */
    @Test
    public void test_memorySeatUpdateProcesses() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
        when(mPersonalAccountDatabase
                .getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ZERO,
                mPersonalAccountData.getId())).thenReturn(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ONE);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("memorySeatUpdateProcess", int.class, int.class);
        privateMethod.setAccessible(true);

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);


        when(dbInstance.getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getId()).thenReturn(DB_FAILURE);

        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test memorySeatUpdateProcessForMemorySeatNumbers
     */
    @Test
    public void test_memorySeatUpdateProcessForMemorySeatNumbers() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
        when(mPersonalAccountDatabase
                .getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ZERO,
                mPersonalAccountData.getId())).thenReturn(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ONE);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("memorySeatUpdateProcessForMemorySeatNumbers", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test memorySeatUpdateProcessForMemorySeatNumberNotZero
     */
    @Test
    public void test_memorySeatUpdateProcessForMemorySeatNumberNotZero() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
        when(mPersonalAccountDatabase
                .getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ZERO,
                mPersonalAccountData.getId())).thenReturn(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ONE);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("memorySeatUpdateProcessForMemorySeatNumberNotZero", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test processMemorySeatAllocation
     */
    @Test
    public void test_processMemorySeatAllocation() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        try {

            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
            when(mPersonalAccountDatabase
                    .getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ZERO,
                    mPersonalAccountData.getId())).thenReturn(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ONE);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("processMemorySeatAllocation", PersonalAccountData.class, int.class, int.class);
            privateMethod.setAccessible(true);

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(DATA_VALUE_ZERO)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountData.getId()).thenReturn(DB_FAILURE);

            privateMethod.invoke(mPersonalAccountManager, mPersonalAccountData, DATA_VALUE_ZERO, DATA_VALUE_ONE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastSetAccountName.
     */

    @Test
    public void test_broadCastSetAccountName() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            when(mActiveAccountHistory.peek()).thenReturn(DATA_VALUE_ZERO);
            when(mPersonalAccountDatabase
                    .getAccountDataByMemorySeat(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountDatabase.setAccountMemorySeat(DATA_VALUE_ZERO,
                    mPersonalAccountData.getId())).thenReturn(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountData.getMemorySeat()).thenReturn(DATA_VALUE_ONE);

            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("broadCastSetAccountName", int.class, String.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE, "");
        } catch (Exception e) {

        }
    }

    /**
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @brief Method to test allocateModuleDataToArrayMap
     */
    @Test
    public void test_allocateModuleDataToArrayMap() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("allocateModuleDataToArrayMap", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test allocateCloudAccountDataToArrayMap
     */
    @Test
    public void test_allocateCloudAccountDataToArrayMap() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("allocateCloudAccountDataToArrayMap", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method to test sendDataToEngineeringMode
     */
    @Test
    public void test_sendDataToEngineeringMode() throws Exception {

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("sendDataToEngineeringMode");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }


    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief Method to test exportDataToDealerMode
     */
    @Test
    public void test_exportDataToDealerMode() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.exportDataToDealerMode();
    }

    /**
     * @brief Method to test setAccountStatus
     */
    @Test
    public void test_activateValetMode() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, PROFILE_6);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_SIX);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAccountData.setAvatarData(mPersonalAccountDatabase
                .getAccountAvatarData(DEFAULT_AVATAR));
        personalAccountData.setName(DEFAULT_ACCOUNT_NAME);
        personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
        personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
        personalAccountData.setSelected(SELECTED_TRUE);
        personalAccountData.setAccountStatus(PersonalAccountConstants.VALET_ACCOUNT);
        when(mPersonalAccountDatabase.getAccountAvatarData(DEFAULT_AVATAR)).thenReturn(personalAvatarData);

        mPersonalAccountManager.activateValetMode();

    }

    /**
     * @brief Method to test setAccountStatus
     */
    @Test
    public void test_activateValetModedata() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(sharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);

        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, PROFILE_6);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_SIX);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setName(DEFAULT_ACCOUNT_NAME);
        personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
        personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
        personalAccountData.setSelected(SELECTED_TRUE);
        personalAccountData.setAccountStatus(PersonalAccountConstants.VALET_ACCOUNT);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.addAccount(any())).thenReturn(DATA_VALUE_ONE);

        Field fieldr = mPersonalAccountManager.getClass().getDeclaredField("mVehicleModel");
        fieldr.setAccessible(true);
        fieldr.set(mPersonalAccountManager, DATA_VALUE_FIFTEEN);

        mPersonalAccountManager.activateValetMode();

    }


    /**
     * @brief Method to test setAccountStatus
     */
    @Test
    public void test_activateValetModedata_valetactive() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(sharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mContext);
        editor.putInt(VALET_MODE_STATUS, DATA_VALUE_ONE);

        mPersonalAccountManager.activateValetMode();

    }

    /**
     * @brief Method to test deactivateValetMode
     */
    @Test
    public void test_deactivateValetMode() throws Exception {

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);

        Field fieldr = mPersonalAccountManager.getClass().getDeclaredField("mVehicleModel");
        fieldr.setAccessible(true);
        fieldr.set(mPersonalAccountManager, DATA_VALUE_FIFTEEN);
        when(mPersonalAccountDatabase.deleteAccount(DATA_VALUE_SIX)).thenReturn(DATA_VALUE_ONE);

        mPersonalAccountManager.deactivateValetMode();
    }
    /**
     * @brief Method to test deactivateValetMode
     */
    @Test
    public void test_deactivateValetMode_data() throws Exception {

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(anyInt())).thenReturn(mPersonalAccountData);


        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountDatabase);

        Field fieldes = mPersonalAccountManager.getClass().getDeclaredField("mVehicleModel");
        fieldes.setAccessible(true);
        fieldes.set(mPersonalAccountManager, DATA_VALUE_FIFTEEN);
        when(mPersonalAccountDatabase.deleteAccount(DATA_VALUE_SIX)).thenReturn(DATA_VALUE_ONE);

        mPersonalAccountManager.deactivateValetMode();
    }






    /**
     * @brief Method to test valetModeStatus.
     */

    @Test
    public void test_valetModeStatus() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {

        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mContext);
        editor.putInt(VALET_MODE_STATUS, DATA_VALUE_ONE);
        mPersonalAccountManager.valetModeStatus();

    }

    /**
     * @brief Method to test accountSwitchStatus
     */
    @Test
    public void test_accountSwitchStatus() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        int status = mPersonalAccountManager.accountSwitchStatus();

    }

    /**
     * @brief Method to test broadcastCallbacks
     */
    @Test
    public void test_broadcastCallbacks() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        RemoteCallbackList<IPersonalAccountListener> callbacks = new RemoteCallbackList<>();
        callbacks.register(null);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mCallbacks");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, callbacks);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadcastCallbacks", int.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_TEN, new Bundle());


    }

    /**
     * @brief Method to test broadCastNotifications
     */
    @Test
    public void test_broadCastNotifications() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastNotifications", int.class, int.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_TEN, DATA_VALUE_ONE, new Bundle());


    }

    /**
     * @brief Method to test broadCastNotifications
     */
    @Test
    public void test_broadCastNotificationss() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastNotifications", int.class, int.class, Bundle.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE, new Bundle());
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test broadCastNotifications
     */
    @Test
    public void test_broadCastNotificationsTWO() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastNotifications", int.class, int.class, Bundle.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE, new Bundle());
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test caseNotifyAccountPropertyChange
     */

    @Test
    public void test_caseNotifyAccountPropertyChange() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        RemoteCallbackList<IPersonalAccountListener> callbacks = new RemoteCallbackList<>();
        callbacks.register(mIPersonalAccountListener);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mCallbacks");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, callbacks);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("caseNotifyAccountPropertyChange", Bundle.class, int.class);
        method.setAccessible(true);

        Bundle mBundle = PowerMockito.mock(Bundle.class);
        Mockito.doNothing().when(mBundle).putInt(PersonalAccountServiceConstants
                .KEY_ACCOUNT_PROPERTY_NAME, DATA_VALUE_ONE);
        mBundle.putInt(PersonalAccountServiceConstants
                .KEY_PROPERTY_VALUE, DATA_VALUE_ONE);
        mBundle.putInt(PersonalAccountServiceConstants
                .KEY_ACCOUNT_ID, DATA_VALUE_ONE);


    }

    /**
     * @brief Method to test initActiveAccountHistory
     */
    @Test
    public void test_initActiveAccountHistory() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> activeAccountHistory = new LinkedList<>();
        activeAccountHistory.push(DATA_VALUE_ONE);
        activeAccountHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveAccountHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("initActiveAccountHistory");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);


    }

    /**
     * @brief Method to test initAccountOrdering
     */
    @Test
    public void test_initAccountOrdering() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mSharedPreferences);
        when(mSharedPreferences.getString(ACCOUNT_ORDER, null)).thenReturn("value");
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mAccountOrder);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("initAccountOrdering");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);

    }

    /**
     * @brief Method to test restoreVehicleModuleSettingsToDefault
     */
    @Test
    public void test_restoreVehicleModuleSettingsToDefault_else() throws NoSuchMethodException, NoSuchFieldException, IllegalAccessException, InvocationTargetException {
        when(PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString()).thenReturn(DATA_VALUE_FOUR);
        mPersonalAccountManager.restoreVehicleModuleSettingsToDefault();
    }

    /**
     * @brief Method to test sortAccountListOrder
     */

    @Test
    public void test_sortAccountListOrder() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);

        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(new PersonalAccountData());
        personalAccountDataList.add(new PersonalAccountData());
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("sortAccountListOrder", List.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, personalAccountDataList);


    }

    /**
     * @brief Method to test initialiseDriverDistractionManager
     */
    @Test
    public void test_initialiseDriverDistractionManager() {
        mPersonalAccountManager.initialiseDriverDistractionManager();
    }

    /**
     * @brief Method to test registerEnggModeCallback
     */
    @Test
    public void test_registerEnggModeCallback() {
        mPersonalAccountManager.registerEnggModeCallback(mIPersonalAccountEnggModeListener);
    }

    /**
     * @brief Method to test registerEnggModeCallback
     */
    @Test
    public void test_registerEnggModeCallback_null() {
        mPersonalAccountManager.registerEnggModeCallback(null);
    }

    /**
     * @brief Method to test resetMemorySeatValue
     */
    @Test
    public void test_resetMemorySeatValue() {
        mPersonalAccountManager.resetMemorySeatValue();
    }

    /**
     * @brief Method to test unRegisterEnggModeCallback
     */
    @Test
    public void test_unregisterEnggModeCallback() {
        mPersonalAccountManager.unRegisterEnggModeCallback(mIPersonalAccountEnggModeListener);
    }

    /**
     * @brief Method to test unRegisterEnggModeCallback
     */
    @Test
    public void test_unregisterEnggModeCallback_null() {
        mPersonalAccountManager.unRegisterEnggModeCallback(null);
    }

    /**
     * @brief Method to test restoreAccountDataValues
     */
    @Test
    public void test_restoreAccountDataValues() {
        mPersonalAccountManager.restoreAccountDataValues("test");
    }

    /**
     * @brief Method to test getAccountName
     */
    @Test
    public void test_getAccountName() throws IllegalAccessException, NoSuchFieldException {
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        boolean mPersonalAccountInitialised = true;
        Field fieldrs = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountInitialised");
        fieldrs.setAccessible(true);
        fieldrs.set(mPersonalAccountManager, mPersonalAccountInitialised);
        String name = mPersonalAccountManager.getAccountName();
        Assert.assertSame(name, "");
    }

    /**
     * @brief Method to test clearAllAccountHistory
     */
    @Test
    public void test_clearAllAccountHistory() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {


        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("clearAllAccountHistory");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test clearAllAccountHistory
     */
    @Test
    public void test_clearAllAccountHistory_null() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, null);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("clearAllAccountHistory");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test setValetModePinNumber
     */
    @Test
    public void test_setvaletModePin() throws NoSuchFieldException, IllegalAccessException {

        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mContext);
        mPersonalAccountManager.setValetModePinNumber("1111");

        verify(editor, atLeast(DATA_VALUE_ONE)).putString(PersonalAccountServiceConstants
                .VALET_PIN_NUMBER, "1111");

    }

    /**
     * @brief Method to test getValetModePinNumber
     */
    @Test
    public void test_getvaletModePin() {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        mPersonalAccountManager.getValetModePinNumber();
    }

    /**
     * @brief Method to test getLastActiveProfileScreen
     */
    @Test
    public void test_getLastActiveProfileScreen() {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);

        mPersonalAccountManager.getLastActiveProfileScreen();
    }

    /**
     * @brief Method to test setLastActiveProfileScreen
     */

    @Test
    public void test_setLastActiveProfileScreen() throws NoSuchFieldException, IllegalAccessException {

        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);

        Field mPersonalAccountPreference = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountPreference");
        mPersonalAccountPreference.setAccessible(true);
        mPersonalAccountPreference.set(mPersonalAccountManager, mock(PersonalAccountPreference.class));

        mPersonalAccountManager.setLastActiveProfileScreen(DATA_VALUE_ONE);
    }


    /**
     * @throws RemoteException throws the exception
     * @brief Method to test getCloudConnectionStatus
     */
    @Test
    public void test_getCloudConnectionStatus() throws Exception {
        mPersonalAccountManager.getCloudConnectionStatus();
    }

    /**
     * @brief Method to test saveToSharedPreference
     */
    @Test
    public void test_savePreference() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("saveSharedPreference");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test saveToSharedPreference
     */
    @Test
    public void test_saveToSharedPreference() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {


        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("saveToSharedPreference", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "", "");
    }

    /**
     * @brief Method to test removeDuplicateElements
     */
    @Test
    public void test_removeDuplicateElements() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {

        int[] array = {DATA_VALUE_ELEVEN, DATA_VALUE_ONE, DATA_VALUE_ELEVEN};
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("removeDuplicateElements", int[].class);
        method.setAccessible(true);
        int[] newArray = (int[]) method.invoke(mPersonalAccountManager, array);
        int[] result = {DATA_VALUE_ELEVEN, DATA_VALUE_ONE};
        Assert.assertSame(result.length, newArray.length);

    }

    /**
     * @brief Method to test getUriDetails
     */

    @Test(expected = NullPointerException.class)
    public void test_getUriDetails() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getUriDetails", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "");
    }

    /**
     * @brief Method to test broadCastDataToEngMode.
     */
    @Test
    public void test_broadCastDataToEngMode() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {

        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastDataToEngMode", int.class, String.class, String.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, "", "");
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastProfileChangeToCloud.
     */
    @Test
    public void test_broadCastDataToDealerMode() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastDataToDealerMode", int.class, String.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, "");
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastProfileChangeToCloud
     */

    @Test
    public void test_broadCastSettingsChangeToCloud() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastSettingsChangeToCloud", int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastProfileChangeToCloud
     */
    @Test
    public void test_broadCastProfileChangeToCloud() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastProfileChangeToCloud", int.class, String.class, String.class, Uri.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, "", "", null);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastErrorStatusToCloud
     */
    @Test
    public void test_broadCastErrorStatusToCloud() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadCastErrorStatusToCloud", int.class, int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadcastNotifyProfilePropertyChangeFromCloudToOtherModule
     */
    @Test
    public void test_broadcastNotifyProfilePropertyChangeFromCloudToOtherModule() throws Exception {
        try{
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadcastNotifyProfilePropertyChangeFromCloudToOtherModule", int.class, String.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, "Driver");
        }catch (Exception e){

        }
    }

    /**
     * @brief Method to test processSyncTypeErrorStatus
     */

    @Test
    public void test_processNotifyProfileChangeToCloud() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processNotifyProfileChangeToCloud", String.class, String.class, Uri.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "", "", null);
    }

    /**
     * @brief Method to test processSyncTypeErrorStatus
     */
    @Test
    public void test_processSyncTypeErrorStatus_download() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processSyncTypeErrorStatus", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, CLOUD_DOWNLOAD_SYNC_TYPE_KEY);
    }

    /**
     * @brief Method to test processSyncTypeErrorStatus
     */
    @Test
    public void test_processSyncTypeErrorStatus_upload() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processSyncTypeErrorStatus", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, CLOUD_UPLOAD_SYNC_TYPE_KEY);
    }

    /**
     * @brief Method to test processSyncTypeErrorStatus
     */
    @Test
    public void test_processSyncTypeErrorStatus_null() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processSyncTypeErrorStatus", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "");
    }

    /**
     * @brief Method to test allocateMemorySeatToOtherProfile
     */
    @Test
    public void test_allocateMemorySeatToOtherProfile() throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, InvocationTargetException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("allocateMemorySeatToOtherProfile", int.class, int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test createDefaultAccount
     */

    @Test
    public void test_createDefaultAccount_success() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {

        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(sharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);

        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, PROFILE_6);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_SIX);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setName(DEFAULT_ACCOUNT_NAME);
        personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
        personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
        personalAccountData.setSelected(SELECTED_TRUE);
        personalAccountData.setAccountStatus(PersonalAccountConstants.VALET_ACCOUNT);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountDatabase);
        when(mPersonalAccountDatabase.addAccount(any())).thenReturn(DATA_VALUE_ONE);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("createDefaultAccount");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test createDefaultAccount
     */

    @Test
    public void test_createDefaultAccount() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("createDefaultAccount");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test addDefaultDriverProfileIdToPreference
     */
    @Test
    public void test_addDefaultDriverProfileIdToPreference() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("addDefaultDriverProfileIdToPreference", String.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "driver_one_id", DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getDefaultDriverProfileIdFromPreference
     */
    @Test
    public void test_getDefaultDriverProfileIdFromPreference() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getDefaultDriverProfileIdFromPreference", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "driver_one_id");
    }


    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method to test sendBroadcastIntent
     */
    @Test
    public void test_sendBroadcastIntent() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.queryBroadcastReceivers(intent, DATA_VALUE_ZERO)).thenReturn(matches);
        List rMatches = new ArrayList<>();
        when(matches.iterator()).thenReturn(rMatches.iterator());
        mPersonalAccountManager.sendBroadcastIntent(mContext, intent);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief method to test processImportedDataFromDealerMode
     */
    @Test
    public void test_processImportedDataFromDealerMode() throws Exception {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            personalAccountData.setName("driver");
            personalAccountData.setMemorySeat(DATA_VALUE_ONE);
            personalAccountData.setPopUpSize(DATA_VALUE_ONE);
            personalAccountData.setSelected(DATA_VALUE_ONE);
            personalAccountData.setAccountStatus(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);
            mPersonalAccountManager.processImportedDataFromDealerMode("{\"favorite0\":0,\"favorite1\":1,\"favorite2\":1003}");

        } catch (Exception e) {
        }
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief method to test restoreSettingsDataValues
     */
    @Test(expected = NullPointerException.class)
    public void test_restoreSettingsDataValues() throws IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);
        mPersonalAccountManager.restoreSettingsDataValues("{\"favorite0\":0,\"favorite1\":1,\"favorite2\":1003}");
    }

    /**
     * @brief Method to test getTextLanguage
     */
    @Test
    public void test_getDefaultLan() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int lan = DATA_VALUE_ONE;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, lan);
        Assert.assertEquals(mPersonalAccountManager.getTextLanguage(), lan);
    }

    /**
     * @brief Method to test getVoiceLanguage
     */
    @Test
    public void test_getDefaultVoiceLan() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int lan = DATA_VALUE_ONE;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultVoiceLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, lan);
        Assert.assertEquals(mPersonalAccountManager.getVoiceLanguage(), lan);
    }

    /**
     * @brief Method to test getClusterLanguage.
     */
    @Test
    public void test_getDefaultClusterLan() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int lan = DATA_VALUE_ONE;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultClusterLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, lan);
        Assert.assertEquals(mPersonalAccountManager.getClusterLanguage(), lan);
    }

    /**
     * @brief Method to test getTextLanguageSet
     */
    @Test
    public void test_getTextLanSet() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int[] lan = {DATA_VALUE_ONE, DATA_VALUE_TWO, DATA_VALUE_THREE};
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguageSet");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, lan);
        Assert.assertEquals(mPersonalAccountManager.getTextLanguageSet().length, lan.length);
    }

    /**
     * @brief Method to test getVoiceLanguageSet
     */
    @Test
    public void test_getVoiceLanSet() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int[] lan = {DATA_VALUE_ONE, DATA_VALUE_TWO, DATA_VALUE_THREE};
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultVoiceLanguageSet");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, lan);
        Assert.assertEquals(mPersonalAccountManager.getVoiceLanguageSet().length, lan.length);
    }

    /**
     * @brief Method to test getClusterLanguageSet
     */
    @Test
    public void test_getClusterLanSet() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int[] lan = {DATA_VALUE_ONE, DATA_VALUE_TWO, DATA_VALUE_THREE};
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultClusterLanguageSet");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, lan);
        Assert.assertEquals(mPersonalAccountManager.getClusterLanguageSet().length, lan.length);
    }

    /**
     * @brief Method to test getTimerRunningStatus
     */
    @Test
    public void test_getTimerRunStatus() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {

        Assert.assertEquals(DATA_VALUE_ZERO, mPersonalAccountManager.getTimerRunningStatus());
    }

    /**
     * @brief Method to test getLastKnownSxmKey
     */
    @Test
    public void test_getLastKnownSxmKey() throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Assert.assertNull(mPersonalAccountManager.getLastKnownSxmKey());
        String test = "test";
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mSiriusXmProfileKey");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, test);
        Assert.assertEquals("test", mPersonalAccountManager.getLastKnownSxmKey());
    }

    /**
     * @brief Method to test getProfileNumberData
     */
    @Test
    public void test_getProfileNumberDatasix() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getProfileNumberData", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_SIX);
    }

    /**
     * @brief Method to test getProfileNumberData
     */
    @Test
    public void test_getProfileNumberData() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        mAccountOrder.add("3");
        mAccountOrder.add("4");
        mAccountOrder.add("5");
        mAccountOrder.add("6");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getProfileNumberData", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        method.invoke(mPersonalAccountManager, DATA_VALUE_TWO);
        method.invoke(mPersonalAccountManager, DATA_VALUE_THREE);
        method.invoke(mPersonalAccountManager, DATA_VALUE_FOUR);
        method.invoke(mPersonalAccountManager, DATA_VALUE_FIVE);
        method.invoke(mPersonalAccountManager, DATA_VALUE_SIX);
    }

    /**
     * @brief Method to test registerVehicleModuleCallback
     */
    @Test
    public void test_registerVehicleModuleCallback() throws NoSuchMethodException, NoSuchFieldException, IllegalAccessException, InvocationTargetException {
        RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
                RemoteCallbackList<>();
        mPersonalAccountManager.registerVehicleModuleCallback(null);
        mPersonalAccountManager.registerVehicleModuleCallback(mIPersonalAccountVehicleListener);

    }

    /**
     * @brief Method to test unregisterVehicleModuleCallback
     */
    @Test
    public void test_unRegisterVehicleModuleCallback() throws NoSuchMethodException, NoSuchFieldException, IllegalAccessException, InvocationTargetException {
        RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
                RemoteCallbackList<>();
        mPersonalAccountManager.unregisterVehicleModuleCallback(null);
        mPersonalAccountManager.unregisterVehicleModuleCallback(mIPersonalAccountVehicleListener);

    }
    /**
     * @brief Method to test restoreVehicleModuleSettingsToDefault
     */
    @Test
    public void test_restoreVehicleModuleSettingsToDefault() throws Exception {
        try {
            PowerMockito.when(PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(true);

            Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
            mIsClearOrRestoreRequest.setAccessible(true);
            mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

            mPersonalAccountManager.restoreVehicleModuleSettingsToDefault();
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test restoreVehicleModuleSettingsToDefault pnet
     */
    @Test
    public void test_restoreVehicleModuleSettingsToDefaultpnet() throws Exception {
        try {
            PowerMockito.when(PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(true);

            Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
            mIsClearOrRestoreRequest.setAccessible(true);
            mIsClearOrRestoreRequest.set(mPersonalAccountManager, true);

            mPersonalAccountManager.restoreVehicleModuleSettingsToDefault();
        } catch (Exception e) {

        }
    }



    /**
     * @brief Method to test restoreVehicleModuleSettingsToDefault
     */
    @Test
    public void test_restoreVehicleModuleSettingsToDefault_RU() throws NoSuchMethodException, NoSuchFieldException, IllegalAccessException, InvocationTargetException {
        try {
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
            when(mPersonalAccountVehicleConfigManager.getCanNode35()).thenReturn(DATA_VALUE_ONE);

            mPersonalAccountManager.isValidVehicleModel(PersonalAccountConstants.VehicleModel.RU);
            mPersonalAccountManager.restoreVehicleModuleSettingsToDefault();
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test clearPersonalAccountDataForVehicleModule
     */
    @Test(expected = NullPointerException.class)
    public void test_clearPersonalAccountDataForVehicleModule() throws NoSuchMethodException, NoSuchFieldException, IllegalAccessException, InvocationTargetException {
        RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
                RemoteCallbackList<>();
        mPersonalAccountManager.clearPersonalAccountDataForVehicleModule(DATA_VALUE_ONE);

    }

    /**
     * @throws InvocationTargetException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief method to test onSettingsLoaded
     */
    @Test
    public void test_onSettingsLoaded() throws InvocationTargetException, NoSuchFieldException, IllegalAccessException, NoSuchMethodException {
        try {
            boolean mIsClearOrRestoreRequest = false;
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
            RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
                    RemoteCallbackList<>();
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ZERO);
            mActiveHistory.push(DATA_VALUE_ONE);
            Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, mActiveHistory);


            LinkedList<Integer> mActiveHistorys = new LinkedList<>();
            mActiveHistorys.push(DATA_VALUE_ONE);
            mActiveHistorys.push(DATA_VALUE_TWO);
            Field fieldss = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fieldss.setAccessible(true);
            fieldss.set(mPersonalAccountManager, mActiveHistorys);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
            mPersonalAccountManager.onSettingsLoaded(false);

        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test onSettingsLoaded
     */
    @Test
    public void test_onSettingsLoaded_valetfalse() throws InvocationTargetException, NoSuchFieldException, IllegalAccessException, NoSuchMethodException {
        try {
            boolean mIsClearOrRestoreRequest = false;
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
            RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
                    RemoteCallbackList<>();
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ZERO);
            mActiveHistory.push(DATA_VALUE_ONE);
            Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, mActiveHistory);


            LinkedList<Integer> mActiveHistorys = new LinkedList<>();
            mActiveHistorys.push(DATA_VALUE_ONE);
            mActiveHistorys.push(DATA_VALUE_TWO);
            Field fieldes = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            fieldes.setAccessible(true);
            fieldes.set(mPersonalAccountManager, mActiveHistorys);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstancess = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstancess.setAccessible(true);
            mPersonalAccountDatabaseInstancess.set(mPersonalAccountManager, dbInstance);

            Field f = mPersonalAccountManager.getClass().getDeclaredField("mProfileChangeFromInit");
            f.setAccessible(true);
            f.set(mPersonalAccountManager, false);

            editor.putInt(VALET_MODE_STATUS, DATA_VALUE_ONE);
            mPersonalAccountManager.valetModeStatus();

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
            mPersonalAccountManager.onSettingsLoaded(false);

        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test onSettingsLoaded
     */
    @Test
    public void test_onSettingsLoaded_() throws InvocationTargetException, NoSuchFieldException, IllegalAccessException, NoSuchMethodException {
        boolean mIsClearOrRestoreRequest = false;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
                RemoteCallbackList<>();
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ZERO);
        mActiveHistory.push(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);


        LinkedList<Integer> mActiveHistorys = new LinkedList<>();
        mActiveHistorys.push(DATA_VALUE_ONE);
        mActiveHistorys.push(DATA_VALUE_TWO);
        Field fieldrs = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fieldrs.setAccessible(true);
        fieldrs.set(mPersonalAccountManager, mActiveHistorys);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        Field f = mPersonalAccountManager.getClass().getDeclaredField("mHmiShowWelcomePopup");
        f.setAccessible(true);
        f.set(mPersonalAccountManager, true);

        Field fs = mPersonalAccountManager.getClass().getDeclaredField("mProfileSwitch");
        fs.setAccessible(true);
        fs.set(mPersonalAccountManager, false);

        mPersonalAccountManager.onSettingsLoaded(true);
    }

    /**
     * @brief Method to test setStatusBarIcon
     */
    @Test
    public void test_setStatusBarIcon() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ZERO);
        mActiveHistory.push(DATA_VALUE_ONE);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_TWO);
        personalAccountData.setName("Driver");
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("setStatusBarIcon", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, personalAccountData.getId());

    }

    /**
     * @brief Method to test setTextAsStatusBarAvatar
     */
    @Test(expected = NullPointerException.class)
    public void test_setTextAsStatusBarAvatar() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ZERO);
        mActiveHistory.push(DATA_VALUE_ONE);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("setTextAsStatusBarAvatar", PersonalAccountData.class);
        method.setAccessible(true);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setName("test");
        PersonalAvatarData avatarData = new PersonalAvatarData();
        avatarData.setFirstResourceId("ic_profile_locked_100");
        avatarData.setSecondResourceId("ic_profile_locked_100");
        personalAccountData.setAvatarData(avatarData);
        method.invoke(mPersonalAccountManager, personalAccountData);

    }

    /**
     * @brief Method to test setTextAsStatusBarAvatar
     */
    @Test(expected = NullPointerException.class)
    public void test_setTextAsStatusBarAvatar_null() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ZERO);
        mActiveHistory.push(DATA_VALUE_ONE);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("setTextAsStatusBarAvatar", PersonalAccountData.class);
        method.setAccessible(true);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        PersonalAvatarData avatarData = new PersonalAvatarData();
        personalAccountData.setAvatarData(avatarData);
        method.invoke(mPersonalAccountManager, personalAccountData);

    }

    /**
     * @brief Method to test getColorBasedBitmap
     */
    @Test
    public void test_getColorBasedBitmap() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getColorBasedBitmap", String.class, String.class, String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "text", "test", "test");

    }

    /**
     * @brief Method to test initTimerTimeRemaining
     */
    @Test
    public void test_initTimerTimeRemaining() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("initTimerTimeRemaining");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);

    }

    /**
     * @brief Method to test notifyDriverRecallResponse
     */
    @Test
    public void test_notifyDriverRecallResponse() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyDriverRecallResponse(DATA_VALUE_ZERO);

    }

    /**
     * @brief Method to test notifyDriverRecallResponse
     */
    @Test
    public void test_notifyDriverRecallResponse_notNull() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyDriverRecallResponse(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test notifyBatteryRemovalStatus
     */
    @Test
    public void test_notifyBatteryRemovalStatus() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyBatteryRemovalStatus((byte) 01);

    }

    /**
     * @brief Method to test deactivateValetMode
     */
    @Test
    public void test_deactivevaletmodel() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.deactivateValetMode();
    }

    /**
     * @throws InvocationTargetException
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     * @brief method to test notifyDriverActionResponse
     */
    @Test
    public void test_notifyDriverActionResponse() throws Exception {
        byte[] data = {DATA_VALUE_ONE, DATA_VALUE_ZERO, DATA_VALUE_ONE};
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);

        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getVehicleModel()).thenReturn(DATA_VALUE_FIFTYTHREE);
        mPersonalAccountManager.notifyDriverActionResponse(data);
    }

    /**
     * @brief Method to test notifyDriverActionResponse
     */
    @Test
    public void test_notifyDriverActionResponses() throws Exception {
        byte[] data = {DATA_VALUE_ZERO, DATA_VALUE_ONE, DATA_VALUE_TWO};

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);

        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);

        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);

        when(mPersonalAccountVehicleConfigManager.getVehicleModel()).thenReturn(DATA_VALUE_FIFTYTHREE);

        when(mPersonalAccountDatabase
                .getAccountDataByMemorySeat(anyInt())).thenReturn(mPersonalAccountData);

        mPersonalAccountManager.notifyDriverActionResponse(data);
    }

    /**
     * @brief Method to test notifyDriverActionResponse
     */
    @Test
    public void test_notifyDriverActionResponseTHREE() throws Exception {
        byte[] data = {0x01, 0x02, 0x03};
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstancea = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstancea.setAccessible(true);
        mPersonalAccountDatabaseInstancea.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);

        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);

        when(PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString()).thenReturn(PersonalAccountConstants.VehicleModel.DT);
        mPersonalAccountManager.notifyDriverActionResponse(data);
    }

    /**
     * @throws InvocationTargetException
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     * @brief method to test notifyDriverActionResponse
     */
    @Test
    public void test_notifyDriverActionResponse_hard_key_set() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        byte[] data = {0x01, 0x02, 0x03};
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);
        mPersonalAccountManager.notifyDriverActionResponse(data);
    }

    /**
     * @brief Method to test clearRestoreClearPersonalDataFlag
     */
    @Test
    public void test_clearRestoreClearPersonalDataFlag() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.clearRestoreClearPersonalDataFlag();

    }

    /**
     * @brief Method to test processTimeHandlerForClearPersonalData
     */
    @Test
    public void test_processTimeHandlerForClearPersonalData() {
        mPersonalAccountManager.processTimeHandlerForClearPersonalData(PersonalAccountConstants.VehicleModel.COMPASS, DATA_VALUE_ONE);

    }

    /**
     * @brief Method to test notifyClearPersonalDataResponse
     */
    @Test
    public void test_pnotifyClearPersonalDataResponse() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.registerVehicleModuleCallback(mIPersonalAccountVehicleListener);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mVehicleModel");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, DATA_VALUE_FIFTEEN);

        mPersonalAccountManager.notifyClearPersonalDataResponse();

    }

    /**
     * @brief Method to test handlemessage on onTuneKnobBrowseEnter.
     */
    @Test
    public void test_pnotifyClearPersonalDataResponsers() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        Field mSharedPreferencess = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        mSharedPreferencess.setAccessible(true);
        mSharedPreferencess.set(mPersonalAccountManager, false);


        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstancea = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstancea.setAccessible(true);
        mPersonalAccountDatabaseInstancea.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        when(PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString()).thenReturn(PersonalAccountConstants.VehicleModel.ARGOX);


        mPersonalAccountManager.notifyClearPersonalDataResponse();

    }


    /**
     * @brief method to test restoreDefaultSettingResponseWl
     */
    @Test
    public void test_restoreDefaultSettingResponseWl_null() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(null);
        mPersonalAccountManager.restoreDefaultSettingResponseWl();

    }

    /**
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     * @brief method to test restoreDefaultSettingResponseWl
     */
    @Test
    public void test_restoreDefaultSettingResponseWl() throws Exception, IllegalAccessException, NoSuchFieldException, InvocationTargetException {

        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstancew = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstancew.setAccessible(true);
            mPersonalAccountDatabaseInstancew.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
            mPersonalAccountManager.restoreDefaultSettingResponseWl();
        } catch (Exception e) {

        }


    }

    /**
     * @brief Method to test getPersonalAccountDataValues
     */
    @Test
    public void test_getPersonalAccountDataValues() {
        int[] array = mPersonalAccountManager.getPersonalAccountDataValues();
        Assert.assertNotSame(DATA_VALUE_ZERO, array.length);

    }

    /**
     * @brief Method to test changeAccountMemorySeat
     */
    @Test
    public void test_changeAccountMemorySeat() {
        mPersonalAccountManager.changeAccountMemorySeat(DATA_VALUE_ZERO, DATA_VALUE_ONE);

    }

    /**
     * @brief Method to test startTimers
     */
    @Test
    public void test_startTimers() {
        mPersonalAccountManager.startTimers(DATA_VALUE_ONE);

    }

    /**
     * @brief Method to test startTimer
     */
    @Test
    public void test_startTimer() {
        mPersonalAccountManager.startTimer();

    }

    /**
     * @brief Method to test startTimersForClearPersonalData
     */
    @Test
    public void test_startTimersForClearPersonalData() {
        mPersonalAccountManager.startTimersForClearPersonalData(DATA_VALUE_ONE);

    }

    /**
     * @brief Method to test notifyClearPersonalData
     */
    @Test
    public void test_notifyClearPersonalData() {
        try {
            mPersonalAccountManager.notifyClearPersonalData(DATA_VALUE_NINE, DATA_VALUE_ONE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test notifyClearPersonalData
     */
    @Test
    public void test_notifyClearPersonalDatazero() {
        try {
            mPersonalAccountManager.notifyClearPersonalData(DATA_VALUE_NINE, DATA_VALUE_ZERO);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test clearPersonalDataFromVehicle
     */
    @Test
    public void test_clearPersonalDataFromVehiclenine() throws Exception {
        try {
            Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
            mIsClearOrRestoreRequest.setAccessible(true);
            mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

            Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
            when(mPersonalAccountVehicleConfigManager.getCanNode35()).thenReturn(DATA_VALUE_ONE);

            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("clearPersonalDataFromVehicle", int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_THREE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test clearPersonalDataFromVehicle pnet
     */
    @Test
    public void test_clearPersonalDataFromVehicle() throws Exception {
        try {
            PowerMockito.when(PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(true);
            Field fs = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
            fs.setAccessible(true);
            fs.set(mPersonalAccountManager, true);

            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("clearPersonalDataFromVehicle", int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_THREE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test isTelematicSignalSupported
     */
    @Test
    public void test_isTelematicSignalSupported() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("isTelematicSignalSupported");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test processProfilePropertyChanges
     */
    @Test
    public void test_processProfilePropertyChanges() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processProfilePropertyChanges");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test broadcastNotifyProfilePropertyChangesToOtherModule
     */
    @Test
    public void test_broadcastNotifyProfilePropertyChangesToOtherModule() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadcastNotifyProfilePropertyChangesToOtherModule", int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test addProfileDataToSecondPartyApp
     */
    @Test
    public void test_addProfileDataToSecondPartyApp() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("addProfileDataToSecondPartyApp");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test addProfileDataToSecondPartyApp null
     */
    @Test
    public void test_addProfileDataToSecondPartyApp_null() throws Exception {

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("addProfileDataToSecondPartyApp");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test defaultProfileAndMemorySeatArrangementsInWl
     */

    @Test
    public void test_defaultProfileAndMemorySeatArrangementsInWltwo() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName(DEFAULT_SECOND_ACCOUNT_NAME);
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("defaultProfileAndMemorySeatArrangementsInWl");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test defaultProfileAndMemorySeatArrangementsInWl
     */
    @Test
    public void test_defaultProfileAndMemorySeatArrangementsInWls() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstanceq = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstanceq.setAccessible(true);
        mPersonalAccountDatabaseInstanceq.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("defaultProfileAndMemorySeatArrangementsInWl");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test defaultProfileAndMemorySeatArrangementsInWl
     */
    @Test
    public void test_defaultProfileAndMemorySeatArrangementsInWlTHREE() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_THREE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("defaultProfileAndMemorySeatArrangementsInWl");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test getPassengerMemorySeatPopupText
     */
    @Test
    public void test_getPassengerMemorySeatPopupText() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getPassengerMemorySeatPopupText", int.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test getPassengerMemorySeatPopupText
     */
    @Test(expected = NullPointerException.class)
    public void test_getPassengerMemorySeatPopupTexts() throws Exception {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getPassengerMemorySeatPopupText", int.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test getPassengerMemorySeatPopupText
     */
    @Test
    public void test_getPassengerMemorySeatPopupTextZero() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("getPassengerMemorySeatPopupText", int.class, int.class, int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ZERO, DATA_VALUE_TWO);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastRestoreSettingsToDefault
     */
    @Test
    public void test_broadCastClearDataFromVehicle() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastClearDataFromVehicle", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test broadCastRestoreSettingsToDefault
     */
    @Test
    public void test_broadCastClearDataFromVehiclezero() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastClearDataFromVehicle", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test broadCastRestoreSettingsToDefault
     */
    @Test
    public void test_broadCastRestoreSettingsToDefault() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastRestoreSettingsToDefault", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test broadCastRestoreSettingsToDefault
     */
    @Test
    public void test_broadCastRestoreSettingsToDefaults() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastRestoreSettingsToDefault", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test broadCastRestoreSettingsToDefault
     */
    @Test
    public void test_broadCastRestoreSettingsToDefaultTWO() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastRestoreSettingsToDefault", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_TWO, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test sendChangeStatusToCloud
     */
    @Test
    public void test_sendChangeStatusToCloud() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("sendChangeStatusToCloud");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test broadcastProfilePropertyChangeToCloud
     */
    @Test
    public void test_processNotifyProfilePropertyChangeToCloud() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processNotifyProfilePropertyChangeToCloud", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test broadcastProfilePropertyChangeToCloud
     */
    @Test(expected = NullPointerException.class)
    public void test_broadcastProfilePropertyChangeToCloud() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadcastProfilePropertyChangeToCloud", int.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test notifyRestoreDefaultSettingResponse
     */
    @Test
    public void test_notifyRestoreDefaultSettingResponse_null() throws NoSuchFieldException, IllegalAccessException {
        boolean mIsClearOrRestoreRequest = false;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, null);
        mPersonalAccountManager.getActiveAccount();

        mPersonalAccountManager.notifyRestoreDefaultSettingResponse(DATA_VALUE_ZERO);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief method to test notifyRestoreDefaultSettingResponse
     */
    @Test
    public void test_notifyRestoreDefaultSettingResponse() throws NoSuchFieldException, IllegalAccessException {


        Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        mIsClearOrRestoreRequest.setAccessible(true);
        mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);
        mPersonalAccountManager.notifyRestoreDefaultSettingResponse(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test notifyRestoreDefaultSettingResponse
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyRestoreDefaultSettingResponseTHREE() throws Exception {
        Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        mIsClearOrRestoreRequest.setAccessible(true);
        mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);
        mPersonalAccountManager.notifyRestoreDefaultSettingResponse(DATA_VALUE_THREE);
    }

    /**
     * @brief Method to test notifyRestoreDefaultSettingResponse
     */
    @Test
    public void test_notifyRestoreDefaultSettingResponse_fail() throws NoSuchFieldException, IllegalAccessException {
        boolean mIsClearOrRestoreRequest = true;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        mPersonalAccountManager.notifyRestoreDefaultSettingResponse(DATA_VALUE_ZERO);
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief meyhod to test notifyRestoreDefaultSettingResponseWl
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyRestoreDefaultSettingResponseWlw() throws NoSuchFieldException, IllegalAccessException {

        Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        mIsClearOrRestoreRequest.setAccessible(true);
        mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(anyInt())).thenReturn(personalAccountData);
        mPersonalAccountManager.notifyRestoreDefaultSettingResponseWl();
    }

    /**
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @brief meyhod to test notifyRestoreDefaultSettingResponseWl
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyRestoreDefaultSettingResponseWl() throws NoSuchFieldException, IllegalAccessException {

        Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        mIsClearOrRestoreRequest.setAccessible(true);
        mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(mPersonalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(mPersonalAccountData);
        mPersonalAccountManager.notifyRestoreDefaultSettingResponseWl();
    }


    /**
     * @brief Method to test checkInitiatedMemoryRecallScreen
     */
    @Test(expected = NullPointerException.class)
    public void test_checkInitiatedMemoryRecallScreen() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        int mInitiatedMemoryRecallingScreen = DATA_VALUE_TWO;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mInitiatedMemoryRecallingScreen");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mInitiatedMemoryRecallingScreen);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mInitiatedMemoryRecallAccountId");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, DATA_VALUE_ONE);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("checkInitiatedMemoryRecallScreen");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test setStatusBarAvatar success
     */
    @Test
    public void test_setStatusBarAvatar_success() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mContext);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("setStatusBarAvatar", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, PersonalAccountServiceConstants.IC_VALET_MODE);
    }

    /**
     * @brief Method to test setStatusBarAvatar
     */
    @Test
    public void test_setStatusBarAvatar_fail() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        mContext = null;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("setStatusBarAvatar", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "PersonalAccountServiceConstants.IC_VALET_MODE");
    }

    /**
     * @brief Method to test  subscribeHmiVisibilityChanges.
     */
    @Test
    public void test_subscribeHmiVisibilityChanges() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("subscribeHmiVisibilityChanges", Context.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, mContext);
    }

    /**
     * @brief Method to test removeEventFromDb
     */
    @Test
    public void test_removeEventFromDba() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("removeEventFromDb", int.class, PersonalAccountData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, mPersonalAccountData);
    }

    /**
     * @brief Method to test removeEventFromDb
     */
    @Test
    public void test_removeEventFromDbTWO() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("removeEventFromDb", int.class, PersonalAccountData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_TWO, mPersonalAccountData);
    }

    /**
     * @brief Method to test removeEventFromDb
     */
    @Test
    public void test_removeEventFromDbs() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("removeEventFromDb", int.class, PersonalAccountData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, mPersonalAccountData);
    }

    /**
     * @brief Method to test subscribeHmiVisibilityChanges
     */
    @Test
    public void test_subscribeHmiVisibilityChangesNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        mContext = null;
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("subscribeHmiVisibilityChanges", Context.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, mContext);
    }

    /**
     * @brief Method to test notifyRestoreDefaultSettingResponseWl
     */
    @Test
    public void test_notifyRestoreDefaultSettingResponseWl_fail() throws NoSuchFieldException, IllegalAccessException {
        boolean mIsClearOrRestoreRequest = true;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        mPersonalAccountManager.notifyRestoreDefaultSettingResponseWl();
    }

    /**
     * @brief Method to test restoreDefaultSettingResponseWl
     */
    @Test(expected = NullPointerException.class)
    public void test_restoreDefaultSettingResponseWl_fail() throws NoSuchFieldException, IllegalAccessException {
        boolean mIsClearOrRestoreRequest = true;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        mPersonalAccountManager.registerVehicleModuleCallback(mIPersonalAccountVehicleListener);
        mPersonalAccountManager.restoreDefaultSettingResponseWl();
    }

    /**
     * @brief Method to test onChanged
     */
    @Test(expected = NullPointerException.class)
    public void test_onChanged() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.onChanged(true);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mHmiShowWelcomePopup");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, true);
        mPersonalAccountManager.onChanged(true);

    }

    /**
     * @brief Method to test getProfileNumberValues
     */
    @Test
    public void test_getProfileNumberValues() {
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        int num = mPersonalAccountManager.getProfileNumberValues(personalAccountData);
        Assert.assertSame(DATA_VALUE_ONE, num);

        personalAccountData.setId(DATA_VALUE_TWO);
        num = mPersonalAccountManager.getProfileNumberValues(personalAccountData);
        Assert.assertSame(DATA_VALUE_TWO, num);

        personalAccountData.setId(DATA_VALUE_THREE);
        num = mPersonalAccountManager.getProfileNumberValues(personalAccountData);
        Assert.assertSame(DATA_VALUE_THREE, num);

        personalAccountData.setId(DATA_VALUE_SIX);
        num = mPersonalAccountManager.getProfileNumberValues(personalAccountData);
        Assert.assertSame(DATA_VALUE_SIX, num);

    }

    /**
     * @brief Method to test getProfileNumberValues
     */
    @Test
    public void test_getProfileNumberValues_active() {
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        int num = mPersonalAccountManager.getProfileNumberValues(personalAccountData);
    }

    /**
     * @brief Method to test getProfileNumberValues
     */
    @Test
    public void test_getProfileNumberValues_null() {
        mPersonalAccountManager.getProfileNumberValues(null);
    }

    /**
     * @throws InvocationTargetException
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     * @brief method to test showWelcomePopup null
     */
    @Test
    public void test_showWelcomePopup_null() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstancea = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstancea.setAccessible(true);
        mPersonalAccountDatabaseInstancea.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("showWelcomePopup");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @throws InvocationTargetException
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     * @brief method to test showWelcomePopup
     */
    @Test
    public void test_showWelcomePopup() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("Driver");
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstancea = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstancea.setAccessible(true);
        mPersonalAccountDatabaseInstancea.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccountsByAccountStatus(anyInt())).thenReturn(personalAccountDataList);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("showWelcomePopup");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }


    /**
     * @brief Method to test setPersonalAccountInitialised .
     */
    @Test
    public void test_setPersonalAccountInitialised() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.setPersonalAccountInitialised(true);
    }

    /**
     * @brief Method to test getAdditionalLanguageIdPnet
     */
    @Test
    public void test_getAdditionalLanguageIdPnet() throws Exception {
        mPersonalAccountManager.getAdditionalLanguageIdPnet();
    }

    /**
     * @brief Method to test getAdditionalLanguageIdPnet .
     */
    @Test
    public void test_getAdditionalLanguageIdPnet_arabic() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ARABIC);
        mPersonalAccountManager.getAdditionalLanguageIdPnet();
    }

    /**
     * @brief Method to test getAdditionalLanguageIdAtlantis
     */
    @Test
    public void test_getAdditionalLanguageIdAtlantis() throws Exception {
        vcByte.value = PersonalAccountConstants.AdditionalLanguageProxiCode.ARABIC;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        mPersonalAccountManager.getAdditionalLanguageIdAtlantis();
    }

    /**
     * @brief Method to test hgetAdditionalLanguageIdAtlantis
     */
    @Test
    public void test_getAdditionalLanguageIdAtlantisg() throws Exception {
        vcByte.value = PersonalAccountConstants.AdditionalLanguageProxiCode.ARABIC;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        mPersonalAccountManager.getAdditionalLanguageIdAtlantis();
    }

    /**
     * @brief Method to test getAdditionalLanguageIdAtlantis
     */
    @Test
    public void test_getAdditionalLanguageIdAtlantisa() throws Exception {
        vcByte.value = PersonalAccountConstants.AdditionalLanguageProxiCode.CZECH;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        mPersonalAccountManager.getAdditionalLanguageIdAtlantis();
    }

    /**
     * @brief Method to test getAdditionalLanguageIdAtlantis
     */
    @Test
    public void test_getAdditionalLanguageIdAtlantistwo() throws Exception {
        vcByte.value = PersonalAccountConstants.AdditionalLanguageProxiCode.SLOVAK;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        mPersonalAccountManager.getAdditionalLanguageIdAtlantis();
    }

    /**
     * @brief Method to test getAdditionalLanguageIdAtlantis
     */
    @Test
    public void test_getAdditionalLanguageIdAtlantisTHREE() throws Exception {
        vcByte.value = (byte) PersonalAccountConstants.AdditionalLanguageProxiCode.HUNGARIAN;

        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        mPersonalAccountManager.getAdditionalLanguageIdAtlantis();
    }

    /**
     * @brief Method to test getAdditionalLanguageIdAtlantis
     */
    @Test
    public void test_getAdditionalLanguageIdAtlantisnull() throws Exception {
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(null);

        mPersonalAccountManager.getAdditionalLanguageIdAtlantis();
    }

    /**
     * @brief Method to test notifyKeyValueChange .
     */
    @Test
    public void test_notifyKeyValueChange() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountManager.notifyKeyValueChange(DATA_VALUE_ONE, OPERATION_TRUE);
    }

    /**
     * @brief Method to test notifyKeyValueChange
     */
    @Test
    public void test_notifyKeyValueChange_Vehicle() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountManager.notifyKeyValueChange(DATA_VALUE_ELEVEN, OPERATION_TRUE);
    }

    /**
     * @brief Method to test notifyKeyValueChange
     */
    @Test
    public void test_notifyKeyValueChange_Radio() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountManager.notifyKeyValueChange(DATA_VALUE_NINE, OPERATION_TRUE);
    }

    /**
     * @brief Method to test notifyKeyValueChange
     */
    @Test
    public void test_notifyKeyValueChange_null() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        Field mPersonalAccountTimerHandler = null;
        mPersonalAccountTimerHandler = mPersonalAccountManager.getClass().getDeclaredField("mIsCloudTimerRunning");
        mPersonalAccountTimerHandler.setAccessible(true);
        mPersonalAccountTimerHandler.set(mPersonalAccountManager, DATA_VALUE_TWO);
        mPersonalAccountManager.notifyKeyValueChange(DATA_VALUE_NINE, OPERATION_TRUE);
    }

    /**
     * @brief Method to test getCurrentActiveProfile
     */
    @Test
    public void test_getCurrentActiveProfile() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.getCurrentActiveProfile();
    }

    /**
     * @brief Method to test notifyAppEvent
     */
    @Test
    public void test_notifyAppEvents() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEvent(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test notifyAppEvent
     */
    @Test
    public void test_notifyAppEventone() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEvent(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test notifyAppEvent
     */
    @Test
    public void test_notifyAppEventtwo() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEvent(DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test notifyAppEvent
     */
    @Test
    public void test_notifyAppEventthree() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEvent(DATA_VALUE_THREE);
    }

    /**
     * @brief Method to test notifyAppEvent
     */
    @Test
    public void test_notifyAppEventFOUR() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEvent(DATA_VALUE_FOUR);
    }

    /**
     * @brief Method to test processNotifyGetStarted
     */
    @Test
    public void test_processNotifyGetStarted() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.processNotifyGetStarted();
    }

    /**
     * @brief Method to test setEvent
     */
    @Test(expected = NullPointerException.class)
    public void test_setEvent() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.setEvent(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test setEvent
     */
    @Test(expected = NullPointerException.class)
    public void test_setEventone() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        mPersonalAccountManager.setEvent(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setEvent
     */
    @Test(expected = NullPointerException.class)
    public void test_setEventtwo() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.setEvent(DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test removeevent
     */
    @Test
    public void test_removeEvent() throws Exception {
        try {
            PersonalAccountSecondPartyAppUtility mPersonalAccountSecondPartyAppUtility = mock(PersonalAccountSecondPartyAppUtility.class);
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            personalAccountData.setAccountStatus(DATA_VALUE_ONE);
            personalAccountData.setMemorySeat(DATA_VALUE_ONE);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountSecondPartyAppUtility");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mPersonalAccountSecondPartyAppUtility);
            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            mPersonalAccountManager.removeEvent(DATA_VALUE_ZERO);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test removeevent
     */
    @Test(expected = NullPointerException.class)
    public void test_removeEvents() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        mPersonalAccountManager.removeEvent(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test removeevent
     */
    @Test(expected = NullPointerException.class)
    public void test_removeEventtwo() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        mPersonalAccountManager.removeEvent(DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test allocateAccountDataToArrayMap
     */
    @Test
    public void test_allocateAccountDataToArrayMap() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        mActiveHistory.push(DATA_VALUE_THREE);
        mActiveHistory.push(DATA_VALUE_FOUR);
        mActiveHistory.push(DATA_VALUE_FIVE);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.accountCount()).thenReturn(DATA_VALUE_FIVE);

        Field fs = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        fs.setAccessible(true);
        fs.set(mPersonalAccountManager, mock(SharedPreferences.class));

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);

        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName(DEFAULT_SECOND_ACCOUNT_NAME);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccounts()).thenReturn(personalAccountDataList);

        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(SXM_KEY);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfoList.add(personalAccountModuleInfo);
        when(dbInstance.getAllAccountDataListByAccountId(anyInt())).thenReturn(personalAccountModuleInfoList);


        Field field = mPersonalAccountManager.getClass().getDeclaredField("mLastActiveAccountId");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, DATA_VALUE_FIVE);

        Method method = PersonalAccountManager.class.getDeclaredMethod("allocateAccountDataToArrayMap", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE);

    }

    /**
     * @brief Method to test notifyAppEventManager
     */
    @Test
    public void test_notifyAppEventManager() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEventManager("");
    }

    /**
     * @brief Method to test notifyAppEventManager
     */
    @Test
    public void test_notifyAppEventManagerlater() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEventManager(PersonalAccountConstants.CPA_MAYBE_LATER);
    }

    /**
     * @brief Method to notifyAppEventManager
     */
    @Test
    public void test_notifyAppEventManager_req() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.notifyAppEventManager(PersonalAccountConstants.CPA_CANCEL_REQUEST);
    }

    /**
     * @brief Method to test getEvent
     */
    @Test(expected = NullPointerException.class)
    public void test_getEvent() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.getEvent();
    }

    /**
     * @brief Method to test setAllProfileData.
     */
    @Test
    public void test_setAllProfileData_data() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.setAllProfileData(null);
    }

    /**
     * @brief Method to test setupInitialActiveAccount
     */
    @Test(expected = NullPointerException.class)
    public void test_setupInitialActiveAccount() throws Exception {
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.accountCount()).thenReturn(DATA_VALUE_TEN);

        mPersonalAccountManager.setupInitialActiveAccount(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test setupInitialActiveAccount
     */
    @Test
    public void test_setupInitialActiveAccounts() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        mActiveHistory.push(DATA_VALUE_THREE);
        mActiveHistory.push(DATA_VALUE_FOUR);
        mActiveHistory.push(DATA_VALUE_FIVE);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.accountCount()).thenReturn(DATA_VALUE_FIVE);

        Field fs = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        fs.setAccessible(true);
        fs.set(mPersonalAccountManager, mock(SharedPreferences.class));

        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);

        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName(DEFAULT_SECOND_ACCOUNT_NAME);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccounts()).thenReturn(personalAccountDataList);

        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(SXM_KEY);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfoList.add(personalAccountModuleInfo);
        when(dbInstance.getAllAccountDataListByAccountId(anyInt())).thenReturn(personalAccountModuleInfoList);

        mPersonalAccountPreference = new PersonalAccountPreference(mContext);
        mPersonalAccountPreferenceWrapper = new PersonalAccountPreferenceWrapper(mContext);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);

        mPersonalAccountPreferenceWrapper.putIntPref(anyString(), DATA_VALUE_ONE, DATA_VALUE_FIVE);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt("test", DATA_VALUE_ONE);

        when(mPersonalAccountPreference.getLastCreatedAccountId()).thenReturn(DATA_VALUE_FIVE);


        Field field = mPersonalAccountManager.getClass().getDeclaredField("mLastActiveAccountId");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, DATA_VALUE_FIVE);

        PersonalAccountManager spy = PowerMockito.spy(mPersonalAccountManager);
        PowerMockito.when(spy, method(PersonalAccountManager.class, "allocateAccountDataToArrayMap", int.class))
                .withArguments(anyInt())
                .thenReturn(true);

        mPersonalAccountManager.setupInitialActiveAccount(DATA_VALUE_FIVE);

    }

    /**
     * @brief Method to test setupInitialActiveAccount
     */
    @Test(expected = NullPointerException.class)
    public void test_setupInitialActiveAccountss() throws Exception {
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.accountCount()).thenReturn(DATA_VALUE_ZERO);
        mPersonalAccountManager.setupInitialActiveAccount(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test cancelAccountTimerHandler
     */

    @Test
    public void test_scancelAccountTimerHandler_null() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Field mPersonalAccountTimerHandler = null;
        try {
            mPersonalAccountTimerHandler = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountTimerHandler");
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mPersonalAccountTimerHandler.setAccessible(true);
        mPersonalAccountTimerHandler.set(mPersonalAccountManager, null);

        mPersonalAccountManager.cancelAccountTimerHandler();
    }

    /**
     * @brief Method to test cancelAccountTimerHandler
     */
    @Test
    public void test_scancelAccountTimerHandler() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {

        mPersonalAccountManager.cancelAccountTimerHandler();
    }

    /**
     * @brief Method to test isValidConnectedProfileModel
     */
    @Test
    public void test_isValidConnectedProfileModel_null() throws IllegalAccessException, NoSuchFieldException {
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mVehicleModel");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, DATA_VALUE_FIFTEEN);
        mPersonalAccountManager.isValidConnectedProfileModel();
    }

    /**
     * @brief Method to test notifyAllProfileChangeToCloud .
     */
    @Test
    public void test_notifyAllProfileChangeToCloud() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {

        PersonalAvatarData personalAvatarData = mock(PersonalAvatarData.class);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setAvatarData(personalAvatarData);
        mPersonalAccountManager.notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
    }

    /**
     * @brief Method to test notifyAllProfileChangeToCloud
     */
    @Test
    public void test_notifyAllProfileChangeToCloud_else() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountManager.notifyAllProfileChangeToCloud(null, false);
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeFromCloudToOtherModule .
     */
    @Test
    public void test_notifyProfilePropertyChangeFromCloudToOtherModule() throws InvocationTargetException,
            NoSuchMethodException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("notifyProfilePropertyChangeFromCloudToOtherModule",
                        String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "Driver");
    }

    /**
     * @brief Method to test broadcastNotifyProfilePropertyChangeNotificationCount
     */
    @Test
    public void test_broadcastNotifyProfilePropertyChangeNotificationCount() throws Exception {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("broadcastNotifyProfilePropertyChangeNotificationCount",
                            int.class, int.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }


    /**
     * @brief Method to test notifyTelematicErrorStatus .
     */
    @Test
    public void test_notifyTelematicErrorStatus() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("notifyTelematicErrorStatus", int.class, int.class);
        method.setAccessible(true);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
        mContext.setAccessible(true);
        mContext.set(mPersonalAccountManager, mock(Context.class));

        method.invoke(mPersonalAccountManager, DATA_VALUE_ZERO, DATA_VALUE_THREE);
    }

    /**
     * @brief Method to test notifyTelematicErrorStatus
     */
    @Test
    public void test_notifyTelematicErrorStatusTHREE() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {

        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("notifyTelematicErrorStatus", int.class, int.class);
            method.setAccessible(true);


            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
            mContext.setAccessible(true);
            mContext.set(mPersonalAccountManager, mock(Context.class));


            Field mIsClearOrRestoreRequest = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
            mIsClearOrRestoreRequest.setAccessible(true);
            mIsClearOrRestoreRequest.set(mPersonalAccountManager, false);

            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_THREE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test notifyTelematicErrorStatus
     */
    @Test
    public void test_notifyTelematicErrorStatusnine() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {

        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("notifyTelematicErrorStatus", int.class, int.class);
            method.setAccessible(true);

            Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, true);


            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
            mContext.setAccessible(true);
            mContext.set(mPersonalAccountManager, mock(Context.class));

            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_NINE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test notifyTelematicErrorStatus.
     */
    @Test
    public void test_notifyTelematicErrorStatussfalse() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {

        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("notifyTelematicErrorStatus", int.class, int.class);
            method.setAccessible(true);

            Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, false);


            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
            mContext.setAccessible(true);
            mContext.set(mPersonalAccountManager, mock(Context.class));

            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_NINE);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test notifyTelematicErrorStatus .
     */
    @Test
    public void test_notifyTelematicErrorStatus_other() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {

        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("notifyTelematicErrorStatus", int.class, int.class);
            method.setAccessible(true);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            Field mContext = mPersonalAccountManager.getClass().getDeclaredField("mContext");
            mContext.setAccessible(true);
            mContext.set(mPersonalAccountManager, mock(Context.class));

            method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_FIFTEEN);
        } catch (Exception e) {

        }

    }


    /**
     * @brief Method to test memorySeatRecallResponseProcess .
     */
    @Test
    public void test_memorySeatRecallResponseProcess() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("memorySeatRecallResponseProcess", int.class, String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP);
    }


    /**
     * @brief Method to test getProfileSaveRecall .
     */
    @Test
    public void test_getProfileSaveRecall() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getProfileSaveRecall");
        method.setAccessible(true);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test getClearPersonalDataReqValues .
     */
    @Test
    public void test_getClearPersonalDataReqValues() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getClearPersonalDataReqValues");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test getRestoreDefaultSettingReqValues() .
     */
    @Test
    public void test_getRestoreDefaultSettingReqValues() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getRestoreDefaultSettingReqValues");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }


    /**
     * @brief Method to test sendBroadcastFinishHmi() .
     */
    @Test
    public void test_sendBroadcastFinishHmi() throws InvocationTargetException,
            NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.sendBroadcastFinishHmi();
    }

    /**
     * @brief Method to test getProfilePreferenceStatus() .
     */
    @Test
    public void test_getProfilePreferenceStatus() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.getProfilePreferenceStatus();
    }

    /**
     * @brief Method to test notifyClearPersonalDataResponseWl
     */
    @Test
    public void test_notifyClearPersonalDataResponseWl_fail() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        boolean mIsClearOrRestoreRequest = true;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        mPersonalAccountManager.notifyClearPersonalDataResponseWl();
    }

    /**
     * @brief Method to test clearPersonalDataResponseWl fail .
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyClearPersonalDataResponseWl_success() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        boolean mIsClearOrRestoreRequest = false;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        mPersonalAccountManager.notifyClearPersonalDataResponseWl();
    }

    /**
     * @brief Method to test clearPersonalDataResponseWl fail .
     */
    @Test
    public void test_clearPersonalDataResponseWl_fail() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        boolean mIsClearOrRestoreRequest = true;
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsClearOrRestoreRequest");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mIsClearOrRestoreRequest);
        mPersonalAccountManager.clearPersonalDataResponseWl();
    }

    /**
     * @brief Method to test clearPersonalDataResponseWl .
     */
    @Test
    public void test_clearPersonalDataResponseWl() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountManager.clearPersonalDataResponseWl();
    }

    /**
     * @brief Method to test initAvatarTable() .
     */
    @Test
    public void test_initAvatarTable() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("initAvatarTable");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);

        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test readAvatarDataFromxml() .
     */
    @Test
    public void test_readAvatarDataFromxml() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("readAvatarDataFromxml");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test initializeDatabase() .
     */
    @Test
    public void test_initializeDatabase() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("initializeDatabase", Context.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, mContext);
    }

    /**
     * @brief Method to test initAvatars() .
     */
    @Test
    public void test_initAvatars() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        try {
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("initAvatars", Context.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager, mContext);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test initAvatars() .
     */
    @Test
    public void test_initAvatars_null() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException, NoSuchFieldException {
        Field field = PersonalAccountManager.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mDatabase);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("initAvatars", Context.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, mContext);
    }

    /**
     * @brief Method to test getDataFromCategoryNode() .
     */
    @Test
    public void test_getDataFromCategoryNode_null() throws Exception {

        try {
            NodeList categoryList = null;
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream rawFileStream = PersonalAccountServiceConstants.getRawResource(mContext, AVATAR_RAW_FILE);
            InputSource inputSource = new InputSource(rawFileStream);
            Document doc = builder.parse(inputSource);
            doc.getDocumentElement().normalize();
            NodeList nList = doc.getElementsByTagName(PersonalAccountServiceConstants.TAG_CATEGORIES);
            int catListsize = DATA_VALUE_ZERO;
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; index < DATA_VALUE_FIVE; index++) {
                Element categoryNode = (Element) nList.item(index);
                categoryList = categoryNode.getElementsByTagName(PersonalAccountServiceConstants.TAG_CATEGORY);
                catListsize = categoryList.getLength();
            }
            mPersonalAccountManager.getDataFromCategoryNode(categoryList, catListsize);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test getAdditionalLanguageSet() .
     */
    @Test
    public void test_getAdditionalLanguageSet() throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        mPersonalAccountManager.getAdditionalLanguageSet();
    }

    /**
     * @brief Method to test isValidVehicleModel() .
     */
    @Test
    public void test_isValidVehicleModel() {
        mPersonalAccountManager.isValidVehicleModel(PersonalAccountConstants.VehicleModel.RU);
    }

    /**
     * @brief Method to test isValidVehicleModel
     */
    @Test
    public void test_isValidVehicleModels() {
        mPersonalAccountManager.isValidVehicleModel(DATA_VALUE_TWENTY);
    }

    /**
     * @brief Method to test registerDealerModeCallback.
     */
    @Test
    public void test_registerDealerModeCallback() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.registerDealerModeCallback(mIPersonalAccountDealerModeListener);
    }

    /**
     * @brief Method to test registerDealerModeCallback
     */
    @Test
    public void test_registerDealerModeCallback_null() {
        mPersonalAccountManager.registerDealerModeCallback(null);
    }

    /**
     * @brief Method to test unRegisterDealerModeCallback
     */
    @Test
    public void test_unregisterDealerModeCallback() {
        mPersonalAccountManager.unRegisterDealerModeCallback(mIPersonalAccountDealerModeListener);
    }

    /**
     * @brief Method to test unRegisterDealerModeCallback
     */
    @Test
    public void test_unregisterDealerModeCallback_null() {
        mPersonalAccountManager.unRegisterDealerModeCallback(null);
    }

    /**
     * @brief Method to test getPnetTextLanguage
     */
    @Test
    public void test_getPnetTextLanguage() {
        mPersonalAccountManager.getPnetTextLanguage();
    }

    /**
     * @brief Method to test getTextLanguageSetForPnet
     */
    @Test
    public void test_getTextLanguageSetForPnet() {
        mPersonalAccountManager.getTextLanguageSetForPnet();
    }

    /**
     * @brief Method to test notifyClearRestoreNonReceptionStatus
     */
    @Test
    public void test_notifyClearRestoreNonReceptionStatus() throws NoSuchFieldException, IllegalAccessException {

        try {
            Field fields = PersonalAccountManager.class.getDeclaredField("mClearRestoreLastOperationType");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, DATA_VALUE_TWO);
            mPersonalAccountManager.notifyClearRestoreNonReceptionStatus(DATA_VALUE_NINE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test notifyClearRestoreNonReceptionStatus
     */
    @Test
    public void test_notifyClearRestoreNonReceptionStatuss() throws NoSuchFieldException, IllegalAccessException {

        try {
            Field fields = PersonalAccountManager.class.getDeclaredField("mClearRestoreLastOperationType");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, DATA_VALUE_ONE);

            Field field = PersonalAccountManager.class.getDeclaredField("mRetryClearRestoreCount");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_ZERO);
            mPersonalAccountManager.notifyClearRestoreNonReceptionStatus(DATA_VALUE_NINE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test notifyClearRestoreNonReceptionStatus
     */
    @Test
    public void test_notifyClearRestoreNonReceptionStatusss() throws NoSuchFieldException, IllegalAccessException {

        try {
            Field fields = PersonalAccountManager.class.getDeclaredField("mClearRestoreLastOperationType");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, DATA_VALUE_ZERO);

            Field field = PersonalAccountManager.class.getDeclaredField("mRetryClearRestoreCount");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_ZERO);
            mPersonalAccountManager.notifyClearRestoreNonReceptionStatus(DATA_VALUE_NINE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test notifyClearRestoreNonReceptionStatus
     */
    @Test
    public void test_notifyClearRestoreNonReceptionStatusr() throws NoSuchFieldException, IllegalAccessException {

        try {
            Field fields = PersonalAccountManager.class.getDeclaredField("mClearRestoreLastOperationType");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, DATA_VALUE_ZERO);

            Field field = PersonalAccountManager.class.getDeclaredField("mRetryClearRestoreCount");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_NINE);
            mPersonalAccountManager.notifyClearRestoreNonReceptionStatus(DATA_VALUE_NINE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test notifyClearRestoreNonReceptionStatus
     */
    @Test
    public void test_notifyClearRestoreNonReceptionStatuses() throws NoSuchFieldException, IllegalAccessException {

        try {
            Field fields = PersonalAccountManager.class.getDeclaredField("mClearRestoreLastOperationType");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, DATA_VALUE_ONE);

            Field field = PersonalAccountManager.class.getDeclaredField("mRetryClearRestoreCount");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_NINE);
            mPersonalAccountManager.notifyClearRestoreNonReceptionStatus(DATA_VALUE_NINE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test notifyClearRestoreNonReceptionStatus
     */
    @Test
    public void test_notifyClearRestoreNonReceptionStatusTWO() throws NoSuchFieldException, IllegalAccessException {

        try {
            Field fields = PersonalAccountManager.class.getDeclaredField("mClearRestoreLastOperationType");
            fields.setAccessible(true);
            fields.set(mPersonalAccountManager, DATA_VALUE_TWO);

            Field field = PersonalAccountManager.class.getDeclaredField("mRetryClearRestoreCount");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, DATA_VALUE_NINE);
            mPersonalAccountManager.notifyClearRestoreNonReceptionStatus(DATA_VALUE_NINE);
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test processNotifyProfileListToCloud
     */
    @Test
    public void test_processNotifyProfileListToCloud() throws Exception {

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName(DEFAULT_SECOND_ACCOUNT_NAME);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAccountData.setAvatarData(personalAvatarData);
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccounts()).thenReturn(personalAccountDataList);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processNotifyProfileListToCloud");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test processNotifyProfileListToCloud
     */
    @Test
    public void test_processNotifyProfileListToCloud_null() throws Exception {

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setName(DEFAULT_SECOND_ACCOUNT_NAME);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAccountData.setAvatarData(null);
        personalAccountData.setMemorySeat(DATA_VALUE_TWO);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        personalAccountDataList.add(personalAccountData);
        when(dbInstance.getAllAccounts()).thenReturn(personalAccountDataList);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("processNotifyProfileListToCloud");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test unlockProfileLockStatus
     */
    @Test
    public void test_unlockProfileLockStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("unlockProfileLockStatus");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test setCloudDataTimeOut
     */
    @Test
    public void test_setCloudDataTimeOut() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("setCloudDataTimeOut");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test broadcastEventNotificationCallback
     */
    @Test
    public void test_broadcastEventNotificationCallback() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadcastEventNotificationCallback", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getNewId
     */
    @Test
    public void test_getNewId() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getNewId");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test startCloudDataTimer
     */
    @Test
    public void test_startCloudDataTimer() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = PersonalAccountManager.class.getDeclaredField("mCloudDataTimer");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mCloudDataTimer);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("startCloudDataTimer");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test stopCloudDataTimer
     */
    @Test
    public void test_stopCloudDataTimer() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = PersonalAccountManager.class.getDeclaredField("mCloudDataTimer");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mCloudDataTimer);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("stopCloudDataTimer");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test checkCallbackLimitReached
     */
    @Test
    public void test_checkCallbackLimitNotReached() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("checkCallbackLimitReached", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test checkCallbackLimitReached
     */
    @Test
    public void test_checkCallbackLimitReached() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Field field = PersonalAccountManager.class.getDeclaredField("mCloudSuccessCount");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, DATA_VALUE_ONE);

        Field fields = PersonalAccountManager.class.getDeclaredField("mNotifyCloudCounter");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, DATA_VALUE_ONE);


        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("checkCallbackLimitReached", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_SEVEN);
    }

    /**
     * @brief Method to test addKeyValueTrueStatusToMap
     */
    @Test
    public void test_addKeyValueTrueStatusToMap() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("addKeyValueTrueStatusToMap", int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_SEVEN, OPERATION_TRUE);
    }

    /**
     * @brief Method to test updateCloudStatusInMap
     */
    @Test
    public void test_updateCloudStatusInMap() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("updateCloudStatusInMap", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test loadProfileId
     */
    @Test
    public void test_loadProfileId() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        List<String> mAccountOrder = new ArrayList<>();
        mAccountOrder.add("1");
        mAccountOrder.add("2");
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mAccountOrder);
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("loadProfileId");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test loadProfileId
     */
    @Test
    public void test_loadProfileIdS() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        try {
            List<String> mAccountOrder = new ArrayList<>();
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mAccountOrder");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mAccountOrder);
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("loadProfileId");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test getDefaultAccountName
     */
    @Test
    public void test_getDefaultAccountName() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.getDefaultAccountName("");
    }

    /**
     * @brief Method to test getDefaultAccountName
     */
    @Test
    public void test_getDefaultAccountNames() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.getDefaultAccountName(" ");
    }

    /**
     * @brief Method to test convertSecondPartyAppDataToJsonString
     */
    @Test
    public void test_convertSecondPartyAppDataToJsonString_false() throws Exception {
        try {
            PersonalAccountServiceConstants.setProfileLockedStatus(true);
            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("convertSecondPartyAppDataToJsonString");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test convertSecondPartyAppDataToJsonString
     */
    @Test
    public void test_convertSecondPartyAppDataToJsonString() throws Exception {
        try {
            PersonalAccountServiceConstants.setProfileLockedStatus(false);

            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setPopUpSize(DATA_VALUE_ONE);
            personalAccountData.setName("driver");
            personalAccountData.setId(DATA_VALUE_ONE);
            personalAccountData.setMemorySeat(DATA_VALUE_THREE);
            personalAccountData.setSelected(DATA_VALUE_ONE);
            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            when(mPersonalAccountManager.getActiveAccount())
                    .thenReturn(personalAccountData);
            ArrayMap<String, PersonalAccountModuleInfo> cloudMap = new ArrayMap<>();
            PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
            personalAccountModuleInfo.setSettingValue("");
            personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
            personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
            personalAccountModuleInfo.setSettingKey("");
            cloudMap.put("1", personalAccountModuleInfo);
            when(PersonalAccountProviderManager.getInstance().getCloudAccountDataInfoMap())
                    .thenReturn(cloudMap);


            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("convertSecondPartyAppDataToJsonString");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }

    }

    /**
     * @brief Method to test broadCastProfileListToCloud
     */

    @Test
    public void test_broadCastProfileListToCloud() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        List<FCAProfile> fcaProfileList = new ArrayList<>();
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("broadCastProfileListToCloud", int.class, List.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_ONE, fcaProfileList);


    }


    /**
     * @brief Method to test setHmiIsConnected
     */
    @Test
    public void test_setHmiIsConnected() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.setHmiIsConnected(OPERATION_TRUE);
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeStatus
     */
    @Test
    public void test_mediaNotifyProfilePropertyChangeStatus() throws NoSuchFieldException, IllegalAccessException {
        Field fieldContext = mPersonalAccountManager.getClass().getDeclaredField("sLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountManager, logUtility);
        mPersonalAccountManager.notifyProfilePropertyChangeStatus(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeStatus
     */
    @Test
    public void test_mediaNotifyProfilePropertyChangeStatus_Two() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsCloudTimerRunning");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, DATA_VALUE_TWO);
        mPersonalAccountManager.notifyProfilePropertyChangeStatus(DATA_VALUE_ELEVEN, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeStatus
     */
    @Test
    public void test_mediaNotifyProfilePropertyChangeStatus_Tdfwo() throws NoSuchFieldException, IllegalAccessException {

        mPersonalAccountManager.notifyProfilePropertyChangeStatus(DATA_VALUE_NINE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeStatus
     */
    @Test
    public void test_mediaNotifyProfilePropertyChangeStatus_s() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mIsCloudTimerRunning");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, DATA_VALUE_TWO);
        mPersonalAccountManager.notifyProfilePropertyChangeStatus(DATA_VALUE_NINE, DATA_VALUE_TWO);
    }


    /**
     * @brief Method to test registerProfileManagerCallBack
     */
    @Test
    public void test_registerCallbackForCloudData() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.registerCallBackForCloudData(iPersonalAccountConnectedProfileListener);
    }

    /**
     * @brief Method to test registerCallbackForCloudData with null
     */
    @Test
    public void test_registerCallbackForCloudDataNull() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.registerCallBackForCloudData(null);
    }

    /**
     * @brief Method to test unregisterProfileManagerCallBack
     */
    @Test
    public void test_unregisterCallbackForCloudData() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.unregisterCallbackForCloudData(iPersonalAccountConnectedProfileListener);
    }

    /**
     * @brief Method to test unregisterProfileManagerCallBack with null
     */
    @Test
    public void test_unregisterCallbackForCloudDataNull() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.unregisterCallbackForCloudData(null);
    }

    /**
     * @brief Method to test registerProfileManagerCallBack with not null
     */
    @Test
    public void test_registerProfileManagerCallBack_notNull() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.registerProfileManagerCallBack(iPersonalAccountCloudListener);
    }

    /**
     * @brief Method to test registerProfileManagerCallBack with null
     */
    @Test
    public void test_registerProfileManagerCallBack_null() {
        mPersonalAccountManager.registerProfileManagerCallBack(null);
    }

    /**
     * @brief Method to test unregisterProfileManagerCallBack with not null
     */
    @Test
    public void test_unRegisterProfileManagerCallBack_notNull() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountManager.unregisterProfileManagerCallBack(iPersonalAccountCloudListener);
    }

    /**
     * @brief Method to test unregisterProfileManagerCallBack with null
     */
    @Test
    public void test_unRegisterProfileManagerCallBack_null() {
        mPersonalAccountManager.unregisterProfileManagerCallBack(null);
    }

    /**
     * @brief Method to test setDownloadSyncType
     */
    @Test
    public void test_setDownloadSyncType() {
        mPersonalAccountManager.setDownloadSyncType(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setUploadSyncType
     */
    @Test
    public void test_setUploadSyncType() {
        mPersonalAccountManager.setUploadSyncType(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setUploadSyncType
     */
    @Test
    public void test_getAllSecondPartyAppProfileData() {
        try {
            String data = "abcd";
            mPersonalAccountManager.getAllSecondPartyAppProfileData();
        } catch (Exception e) {
        }
    }

    /**
     * @brief Method to test handlemessage
     */
    @Test(expected = Exception.class)
    public void test_onStateChanged() throws Exception {
        Message message = mock(Message.class);
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager$AppManagerResponseHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAccountManager.class);
        constructor.setAccessible(true);
        Object object = constructor.newInstance(mPersonalAccountManager);
        Method method = innerClass.getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        for (int i = DATA_VALUE_ZERO; i <= DATA_VALUE_ONE; i++) {
            message.arg1 = i;
            method.invoke(object, message);
        }
    }

    /**
     * @brief Method to test getCurrentFcaProfile
     */
    @Test
    public void test_getCurrentFcaProfile() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.getCurrentFcaProfile();
    }

    /**
     * @brief Method to test getFcaProfileList
     */
    @Test
    public void test_getFcaProfileList() {
        mPersonalAccountManager.getFcaProfileList();
    }

    /**
     * @brief Method to test getFcaProfileList.
     */
    @Test
    public void test_getFcaProfileList_true() throws Exception {
        PersonalAccountServiceConstants.setProfileLockedStatus(true);
        mPersonalAccountManager.getFcaProfileList();
    }

    /**
     * @brief Method to test getDownloadSyncType
     */
    @Test
    public void test_getDownloadSyncType() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.getDownloadSyncType();
    }

    /**
     * @brief Method to test getUploadSyncType
     */
    @Test
    public void test_getUploadSyncType() throws NoSuchFieldException, IllegalAccessException {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        mPersonalAccountManager.getUploadSyncType();
    }

    /**
     * @brief Method to test isValidInitiatedMemorySeatModel
     */
    @Test
    public void test_isValidInitiatedMemorySeatModel_RU() {
        mPersonalAccountManager.isValidInitiatedMemorySeatModel(PersonalAccountConstants.VehicleModel.RU);
    }

    /**
     * @brief Method to test isValidHardKeyMemorySeatModel
     */
    @Test
    public void test_isValidInitiatedMemorySeatModel_COMPASS() {
        mPersonalAccountManager.isValidInitiatedMemorySeatModel(PersonalAccountConstants.VehicleModel.COMPASS);
    }

    /**
     * @brief Method to test isValidHardKeyMemorySeatModel
     */
    @Test
    public void test_isValidHardKeyMemorySeatModel_RU() {
        mPersonalAccountManager.isValidHardKeyMemorySeatModel(PersonalAccountConstants.VehicleModel.RU);
    }

    /**
     * @brief Method to test isValidHardKeyMemorySeatModel
     */
    @Test
    public void test_isValidHardKeyMemorySeatModel_COMPASS() {
        mPersonalAccountManager.isValidHardKeyMemorySeatModel(PersonalAccountConstants.VehicleModel.COMPASS);
    }

    /**
     * @brief Method to test getMemorySeatAvailability
     */
    @Test
    public void test_getMemorySeatAvailability_RU() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mPersonalAccountVehicleConfigManager);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        mPersonalAccountManager.getMemorySeatAvailability(PersonalAccountConstants.VehicleModel.RU);
    }

    /**
     * @brief Method to test getMemorySeatAvailability
     */
    @Test
    public void test_getMemorySeatAvailability_null() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleConfigManager");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        when(mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi()).thenReturn(DATA_VALUE_ONE);
        mPersonalAccountManager.getMemorySeatAvailability(PersonalAccountConstants.VehicleModel.RU);
    }

    /**
     * @brief Method to test updateCloudAvailability
     */
    @Test
    public void test_updateCloudAvailability() {
        mPersonalAccountManager.updateCloudAvailability(true);
    }

    /**
     * @brief Method to test getConvertedDefaultAccountName
     */
    @Test
    public void test_getConvertedDefaultAccountNames() {
        mPersonalAccountManager.getConvertedDefaultAccountName(DEFAULT_DRIVER);
    }

    /**
     * @brief Method to test getConvertedDefaultAccountName
     */
    @Test
    public void test_getConvertedDefaultAccountNameTWO() {
        mPersonalAccountManager.getConvertedDefaultAccountName(DEFAULT_SECOND_DRIVER);
    }

    /**
     * @brief Method to test getConvertedDefaultAccountName
     */
    @Test
    public void test_getConvertedDefaultAccountName_null() {
        mPersonalAccountManager.getConvertedDefaultAccountName("");
    }


    /**
     * @brief Method to test setInitialLanguageSetting
     */
    @Test
    public void test_setInitialLanguageSetting() throws Exception {
//        PowerMockito.when( PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(false);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ARABIC);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mCurrentTextLanguageSet");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, PersonalAccountServiceConstants.LANGUAGE_SET_TWO);

        mPersonalAccountManager.setInitialLanguageSetting();
    }

    /**
     * @brief Method to test setInitialLanguageSetting eng
     */
    @Test
    public void test_setInitialLanguageSetting_eng() throws Exception {
//        PowerMockito.when( PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(false);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ARABIC);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mCurrentTextLanguageSet");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, DATA_VALUE_ONE);

        mPersonalAccountManager.setInitialLanguageSetting();
    }

    /**
     * @brief Method to test setInitialLanguageSetting us
     */
    @Test
    public void test_setInitialLanguageSetting_US() throws Exception {
        PowerMockito.when(PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(true);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ARABIC);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mCurrentTextLanguageSet");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, PersonalAccountServiceConstants.LANGUAGE_SET_TWO);

        mPersonalAccountManager.setInitialLanguageSetting();
    }

    /**
     * @brief Method to test setInitialLanguageSetting
     */
    @Test
    public void test_setInitialLanguageSetting_Arabic() throws Exception {
        PowerMockito.when(PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()).thenReturn(true);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ARABIC);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mCurrentTextLanguageSet");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, DATA_VALUE_ONE);

        mPersonalAccountManager.setInitialLanguageSetting();
    }

    /**
     * @brief Method to test setInitialLanguageSetting
     */
    @Test
    public void test_setInitialLanguageSetting_nil() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.CANADIAN);

        mPersonalAccountManager.setInitialLanguageSetting();
    }


    /**
     * @brief Method to test setDefaultTextLanguageAtl
     */
    @Test
    public void test_setDefaultTextLanguageAtl() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ARABIC);

        List<Integer> mAdditionalLangIdList = new ArrayList<>();
        mAdditionalLangIdList.add(DATA_VALUE_SEVENTEEN);

        Field fields = mPersonalAccountManager.getClass().getDeclaredField("mAdditionalLangIdList");
        fields.setAccessible(true);
        fields.set(mPersonalAccountManager, mAdditionalLangIdList);

        mPersonalAccountManager.setDefaultTextLanguageAtl();
    }

    /**
     * @brief Method to test setDefaultTextLanguagePnet
     */
    @Test
    public void test_setDefaultTextLanguagePnet() {
        mPersonalAccountManager.setDefaultTextLanguagePnet();
    }

    /**
     * @brief Method to test setDefaultTextLanguagePnet
     */
    @Test
    public void test_setDefaultTextLanguagePnet_default() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mDefaultTextLanguage");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, PersonalAccountServiceConstants.Language.ENGLISH);

        mPersonalAccountManager.setDefaultTextLanguagePnet();
    }

    /**
     * @brief Method to test processNotifySettingsChangeToCloud
     */
    @Test
    public void test_processNotifySettingsChangeToCloud() {
        mPersonalAccountManager.processNotifySettingsChangeToCloud();
    }

    /**
     * @brief Method to test getAvatarCategories
     */
    @Test
    public void test_getAvatarCategories() {
        mPersonalAccountManager.getAvatarCategories(OPERATION_FALSE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAvatarByCategory
     */
    @Test
    public void test_getAvatarByCategory() {
        mPersonalAccountManager.getAvatarByCategory("sports");
    }

    /**
     * @brief Method to test updateAccountName
     */
    @Test
    public void test_updateAccountName() {
        mPersonalAccountManager.updateAccountName(DATA_VALUE_ONE, DEFAULT_ACCOUNT_NAME);
    }

    /**
     * @brief Method to test getCurrentCpaAccountName
     */
    @Test
    public void test_getCurrentCpaAccountName() {
        mPersonalAccountManager.getCurrentCpaAccountName();
    }

    /**
     * @brief Method to test processAccountLoadingOnAppResume
     */
    @Test
    public void test_processAccountLoadingOnAppResume() {
        mPersonalAccountManager.processAccountLoadingOnAppResume();
    }

    /**
     * @brief Method to test getCurrentLanguageSet
     */
    @Test
    public void test_getCurrentLanguageSet() {
        mPersonalAccountManager.getCurrentLanguageSet();
    }

    /**
     * @brief Method to test isAvatarIdAvailable
     */
    @Test
    public void test_isAvatarIdAvailable() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("isAvatarIdAvailable", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test getAvailableAvatarData
     */
    @Test
    public void test_getAvailableAvatarData() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getAvailableAvatarData");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test getLanguageId
     */
    @Test
    public void test_getLanguageId() throws Exception {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getLanguageId", Element.class, String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, element, PersonalAccountServiceConstants.TAG_VP_TEXT_LANG_ID);
    }


    /**
     * @brief Method to test isNumeric
     */
    @Test
    public void test_isNumeric() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("isNumeric", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "1");
    }

    /**
     * @brief Method to test defaultMemorySeatArrangementsForClearPersonalData
     */
    @Test
    public void test_defaultMemorySeatArrangementsForClearPersonalData() {
        try {

            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setCpaConnect(CONNECTED_ACCOUNT);
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);


            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("defaultMemorySeatArrangementsForClearPersonalData");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test defaultMemorySeatArrangementsForClearPersonalData
     */
    @Test
    public void test_defaultMemorySeatArrangementsForClearPersonalDatas() {
        try {

            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(mPersonalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setCpaConnect(CONNECTED_ACCOUNT);
            personalAccountData.setMemorySeat(DATA_VALUE_TWO);
            when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
            when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

            when(mPersonalAccountDatabase
                    .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

            Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

            Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstances.setAccessible(true);
            mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);


            Method method = mPersonalAccountManager.getClass()
                    .getDeclaredMethod("defaultMemorySeatArrangementsForClearPersonalData");
            method.setAccessible(true);
            method.invoke(mPersonalAccountManager);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test getAccountNameFromResource
     */
    @Test
    public void test_getAccountNameFromResource() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getAccountNameFromResource", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DEFAULT_NAME);
    }

    /**
     * @brief Method to test getAccountNameFromResource
     */
    @Test
    public void test_getAccountNameFromResourceTWO() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getAccountNameFromResource", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, DEFAULT_SECOND_NAME);
    }

    /**
     * @brief Method to test getAccountNameFromResource
     */
    @Test
    public void test_getAccountNameFromResource_name() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getAccountNameFromResource", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "abc");
    }

    /**
     * @brief Method to test setAllProfileData
     */
    @Test
    public void test_setAllProfileData() throws Exception {
        PersonalAccountServiceConstants.setProfileLockedStatus(false);


        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setCpaConnect(CONNECTED_ACCOUNT);
        personalAccountData.setName("Driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_ONE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        personalAccountData.setAccountStatus(DATA_VALUE_ONE);
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);


        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME, "Driver");
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE, "5");

        mPersonalAccountManager.setAllProfileData(jsonObject.toString());
    }

    /**
     * @brief Method to test setAllProfileData
     */
    @Test
    public void test_setAllProfileData_null() throws Exception {

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();

        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(null);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(null);

        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME, "Driver");
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE, "1");
        mPersonalAccountManager.setAllProfileData(jsonObject.toString());
    }

    /**
     * @brief Method to test checkPackageAvailability
     */
    @Test
    public void test_checkPackageAvailability() throws Exception {
        mPersonalAccountManager.checkPackageAvailability();
    }

    /**
     * @brief Method to test getAccountFcaProfiles
     */
    @Test
    public void test_getAccountFcaProfiles() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_THREE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setFirstResourceId("ic_profile_locked_100");
        personalAvatarData.setSecondResourceId("ic_profile_locked_100");
        personalAccountData.setAvatarData(personalAvatarData);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        mPersonalAccountManager.getAccountFcaProfiles(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAccountFcaProfiles
     */
    @Test
    public void test_getAccountFcaProfiles_null() throws Exception {
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(null);

        mPersonalAccountManager.getAccountFcaProfiles(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test notifyPassengerActionResponse
     */
    @Test
    public void test_notifyPassengerActionResponse() throws Exception {
        try {
            byte[] bytes = {69, 121, 101, 45};
            mPersonalAccountManager.notifyPassengerActionResponse(bytes);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test importSettingsDataValuesFromDealerMode
     */
    @Test
    public void test_importSettingsDataValuesFromDealerMode() throws Exception {
            JSONObject radioSettingsListObject = new JSONObject();
            radioSettingsListObject.put(PersonalAccountServiceConstants
                    .TAG_DATA_KEY, DATA_VALUE_ZERO);
            radioSettingsListObject.put(PersonalAccountServiceConstants
                    .TAG_MODULE_ID, DATA_VALUE_ONE);
            radioSettingsListObject.put(PersonalAccountServiceConstants
                    .TAG_DATA_VALUE, "media");

            JSONArray jsonArray = new JSONArray();
            jsonArray.put(radioSettingsListObject);

        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(DATA_VALUE_TWO);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(DATA_VALUE_ONE);
        when(mPersonalAccountDatabase.getCurrentMaxAccountId()).thenReturn(DATA_VALUE_THREE);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);
        when(mPersonalAccountDatabase.getAccountData(DATA_VALUE_TWO)).thenReturn(personalAccountData);

        when(mPersonalAccountDatabase
                .getAccountData(DATA_VALUE_ONE)).thenReturn(personalAccountData);

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        Field mPersonalAccountDatabaseInstances = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstances.setAccessible(true);
        mPersonalAccountDatabaseInstances.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

       mPersonalAccountManager.importSettingsDataValuesFromDealerMode(jsonArray.toString());

    }

    /**
     * @brief Method to test removeProfileNameFromLogging
     */
    @Test
    public void test_removeProfileNameFromLogging() throws Exception {
        Field field = PersonalAccountManager.class.getDeclaredField("sLogUtility");
        field.setAccessible(true);
        field.set(PersonalAccountManager.class, logUtility);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("removeProfileNameFromLogging", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "abcd");

    }

    /**
     * @brief Method to test getAvatarBitmap
     */
    @Test
    public void test_getAvatarBitmap() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        Drawable drawable = PersonalAccountServiceConstants.getDrawableResource(mContext, PersonalAccountServiceConstants.IC_VALET_MODE);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getAvatarBitmap", Drawable.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, drawable);
    }

    /**
     * @brief Method to test clearSettings null
     */
    @Test
    public void test_clearSettings_null() throws Exception {

        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, null);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("clearSettings", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "");
    }


    /**
     * @brief Method to test clearSettings
     */
    @Test
    public void test_clearSettings() throws Exception {
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mPersonalAccountDatabase);

        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("clearSettings", String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager, "");
    }

    /**
     * @brief Method to test getCloudFeatureAvailability
     */
    @Test
    public void test_getCloudFeatureAvailability() throws Exception {
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mCloudAvailability");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, true);

        Field fs = mPersonalAccountManager.getClass().getDeclaredField("mIsTelematicFeatureAvailable");
        fs.setAccessible(true);
        fs.set(mPersonalAccountManager, true);

        Field field = mPersonalAccountManager.getClass().getDeclaredField("mVehicleModel");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, DATA_VALUE_FIFTEEN);


        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("getCloudFeatureAvailability");
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager);
    }

    /**
     * @brief Method to test createRoundedBitmapDrawable
     */
    @Test
    public void test_createRoundedBitmapDrawable() throws Exception {
        Resources resources = mock(Resources.class);
        Bitmap bitmap = mock(Bitmap.class);
        mPersonalAccountManager.createRoundedBitmapDrawable(resources, bitmap);
    }

    /**
     * @brief Method to test checkDT25yearModel
     */
    @Test
    public void test_checkDT25yearModel() throws Exception {
        mPersonalAccountManager.checkDT25yearModel();
    }


}