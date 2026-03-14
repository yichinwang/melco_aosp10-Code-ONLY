package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static org.junit.experimental.results.ResultMatchers.isSuccessful;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.res.Configuration;
import android.os.LocaleList;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceHandler;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model.ProfileData;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model.ProfileSetting;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.ArtistAndSongAlerts;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Diagnostics;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SupportConfig;
import com.siriusxm.emma.generated.V1UserSettings;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;


/**
 * @brief Junit Test class for Account.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Account.class,
        LogUtility.class,SiriusxmServiceManager.class,StringBuilder.class,ServiceUtil.class,SiriusxmCommonInfo.class,})
@PowerMockListener(AnnotationEnabler.class)

public class AccountTest extends TestCase {


    /**
     * Member variable for keeping the instance of Account
     */
    @InjectMocks
    private Account mAccount;


    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of service manager.
     */
    @Mock
    private ServiceManager mServiceManager;

    /**
     * Member variable for keep current job for executing after profile switch is completed.
     */
    @Mock
    private Runnable mKeepCurrentSetting;

    /**
     * Variable to store the value of ProfileData.
     */

    @Mock
    private AsyncResult<ProfileData> asyncResult;

    /**
     * Variable to store the value of ArtistAndSongAlerts
     */
    @Mock
    private AsyncResult<ArtistAndSongAlerts> asyncResult1;

    /**
     * Variable to store the value of Presets.
     */
    @Mock
    private AsyncResult<Presets> asyncResult2;

    /**
     * Variable to store the value of VectorSportsFavoriteItem
     */
    @Mock
    private AsyncResult<VectorSportsFavoriteItem> asyncResult3;

    @NonNull
    AsyncResult<V1UserSettings> asyncResult4;

    /**
     * Variable to store the value of profileData
     */
    @Mock
    ProfileData profileData;

    /**
     * Variable to store the value of userDataService
     */
    @Mock
    private  IUserDataService userDataService;

    /**
     * Variable to store the value of ProfileSetting
     */
    @Mock
    private ProfileSetting profileSetting;

    /**
     * Variable to store the value of mProfileManager
     */
    @Mock
    ProfileManager mProfileManager;
    StringBuilder stringBuilder;

    /**
     * Variable to store the value of ArtistAndSongAlerts
     */
    @Mock
    private ArtistAndSongAlerts currentProfileAlert;

    /**
     * Variable to store the value of  statusCod
     */
    @Mock
    private StatusCode statusCod;

    String message;

    StringType key;

    String oemId;

    /**
     * Variable to store the value of Configuration
     */
    @Mock
    private Configuration newConfig;

    /**
     * Variable to store the value of SiriusxmServiceManager
     */
    @InjectMocks
    private SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Variable to store the value of SiriusxmCommonInfo
     */
    @Mock
    SiriusxmCommonInfo siriusxmCommonInfo;



    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(siriusxmCommonInfo);
        /*Whitebox.setInternalState(mAccount, "profileData", profileData);
        Whitebox.setInternalState(mAccount, "profileSetting", profileSetting);
        Whitebox.setInternalState(mAccount, "userDataService", userDataService);
        Whitebox.setInternalState(mAccount, "stringBuilder", stringBuilder);
        Whitebox.setInternalState(mAccount, "statusCod", statusCod);
        Whitebox.setInternalState(mAccount, "currentProfileAlert", currentProfileAlert);
        Whitebox.setInternalState(mAccount, "newConfig", newConfig);*/
    }

    /**
     * @brief Method to test getSubscriptionStatus.
     */
    @Test
    public void test_getSubscriptionStatus() throws Exception {
        mAccount.getSubscriptionStatus();
    }

    /**
     * @brief Method to test getSubscriptionStatusFromEmma.
     */

    @Test
    public void test_getSubscriptionStatusFromEmma() throws Exception {
        Whitebox.invokeMethod(mAccount, "getSubscriptionStatusFromEmma");
    }

    /**
     * @brief Method to test getFreeToAirPeriodState.
     */
    @Test
    public void test_getFreeToAirPeriodState() throws Exception {
        mAccount.getFreeToAirPeriodState();
    }

    /**
     * @brief Method to test getTrialDaysRemaining.
     */
    @Test
    public void test_getTrialDaysRemaining() throws Exception {
        mAccount.getTrialDaysRemaining();
    }

    /**
     * @brief Method to test getIsSubscribedChannelFta.
     */
    @Test
    public void test_getIsSubscribedChannelFta() throws Exception {
        mAccount.getIsSubscribedChannelFta();
    }

    /**
     * @brief Method to test getRadioActive.
     */
    @Test
    public void test_getRadioActive() throws Exception {
        mAccount.getRadioActive();
    }

    /**
     * @brief Method to test getBlockExplicit.
     */
    @Test
    public void test_getBlockExplicit() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(mAccount.getServiceManager())).thenReturn(userDataService);
        when(userDataService.getUserSettingsAsync(any())).thenReturn(mock(StatusCode.class));
        mAccount.getBlockExplicit();
    }

    /**
     * @brief Method to test setBlockExplicit.
     */
    @Test
    public void test_setBlockExplicit() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(mAccount.getServiceManager())).thenReturn(userDataService);
        when(userDataService.setFamilySafeAsync(new Bool(any()), any())).thenReturn(mock(StatusCode.class));
        mAccount.setBlockExplicit(true);
    }

    /**
     * @brief Method to test getUserSettingsForFamilySafe.
     */
    @Test
    public void test_getUserSettingsForFamilySafe() throws Exception {
        Whitebox.invokeMethod(mAccount, "getUserSettingsForFamilySafe" );
    }

    /**
     * @brief Method to test getTuneStart.
     */
    @Test
    public void test_getTuneStart() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(mAccount.getServiceManager())).thenReturn(userDataService);
        when(userDataService.getUserSettingsAsync(any())).thenReturn(mock(StatusCode.class));
        mAccount.getTuneStart();
    }

    /**
     * @brief Method to test setTuneStart.
     */
    @Test
    public void test_setTuneStart() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.setTuneStartAsync(any(),any())).thenReturn(mock(StatusCode.class));
        mAccount.setTuneStart(true);
    }

    /**
     * @brief Method to test getOrSetTuneStartFlag.
     */
    @Test
    public void test_getOrSetTuneStartFlag() throws Exception {
        Whitebox.invokeMethod(mAccount, "getOrSetTuneStartFlag");
    }

    /**
     * @brief Method to test getRadioId.
     */
    @Test
    public void test_getRadioId() throws Exception {
        mAccount.getRadioId();
    }

    /**
     * @brief Method to test getContactPhoneNumber.
     */
    @Test
    public void test_getContactPhoneNumber() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getSupportConfigAsync(any())).thenReturn(mock(StatusCode.class));

        mAccount.getContactPhoneNumber();
    }

    /**
     * @brief Method to test switchProfileUsingOemId.
     */
    @Test
    public void test_switchProfileUsingOemId() throws Exception {
        when(SiriusxmCommonInfo.getInstance().isProfileCreated()).thenReturn(true);
        AsyncResult<Boolean> asyncResult = mock(AsyncResult.class);
        Whitebox.invokeMethod(mAccount, "switchProfileUsingOemId","",asyncResult );
        when(SiriusxmCommonInfo.getInstance().isProfileCreated()).thenReturn(false);
        Whitebox.invokeMethod(mAccount, "switchProfileUsingOemId","",asyncResult );

    }

    /**
     * @brief Method to test onProfileChanged.
     */
    @Test
    public void test_onProfileChanged() throws Exception {
        when(SiriusxmServiceManager.getInstance()).thenReturn(mock(SiriusxmServiceManager.class));
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(mock(ProfileManager.class));
        when(SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        when(mProfileManager.isKeepCurrent()).thenReturn(true);
        mAccount.onProfileChanged();
    }

    /**
     * @brief Method to test getSupportWebAddress.
     */
    @Test
    public void test_getSupportWebAddress() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IConversionService conversionService = mock(IConversionService.class);
        when(ServiceUtil.getConversionService(any())).thenReturn(conversionService);
        when(conversionService.getURLConfigAsync(any())).thenReturn(mock(StatusCode.class));
        mAccount.getSupportWebAddress();
    }

    /**
     * @brief Method to test resetSettingsOnReset.
     */
    @Test
    public void test_resetSettingsOnReset() throws NoSuchFieldException, IllegalAccessException {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.resetUserSettingsToDefaults()).thenReturn(mock(StatusCode.class));
        when(userDataService.clearPresets()).thenReturn(mock(StatusCode.class));
        mAccount.resetSettingsOnReset();
        when(ServiceUtil.getUserDataService(any())).thenReturn(null);
        mAccount.resetSettingsOnReset();
    }

    /**
     * @brief Method to test changeProfile.
     */
    @Test
    public void test_changeProfile() throws Exception {
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        Whitebox.invokeMethod(mAccount, "changeProfile", oemId);
    }

    /**
     * @brief Method to test getProfileSettings.
     */
    @Test
    public void test_getProfileSettings() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getSportsFavoritesAsync(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getUserSettingsAsync(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getArtistAndSongAlerts(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mAccount, "getProfileSettings", asyncResult );
    }

    /**
     * @brief Method to test getArtistAndSongAlert.
     */
    @Test
    public void test_getArtistAndSongAlert() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getArtistAndSongAlerts(any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mAccount, "getArtistAndSongAlert",asyncResult1 );
        when( userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(mAccount, "getArtistAndSongAlert",asyncResult1 );

    }

    /**
     * @brief Method to test getPresets.
     */
    @Test
    public void test_getPresets() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mAccount, "getPresets",asyncResult2 );
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(mAccount, "getPresets",asyncResult2 );
    }

    /**
     * @brief Method to test getSportsAlerts.
     */
    @Test
    public void test_getSportsAlerts() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getSportsFavoritesAsync(any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mAccount, "getSportsAlerts",asyncResult3 );
    }

    /**
     * @brief Method to test getUserSettings.
     */
    @Test
    public void test_getUserSettings() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getUserSettingsAsync(any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mAccount, "getUserSettings",asyncResult4 );
    }

    /**
     * @brief Method to test copySettings.
     */
    @Test
    public void test_copySettings() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = mAccount.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(mAccount,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Whitebox.invokeMethod(mAccount, "copySettings",profileData );
    }

    /**
     * @brief Method to test copyFamilySafe.
     */
    @Test
    public void test_copyFamilySafe() throws Exception {
        Whitebox.invokeMethod(mAccount, " copyFamilySafe",userDataService,profileSetting,stringBuilder );
    }

    /**
     * @brief Method to test copyTuneStart.
     */
    @Test
    public void test_copyTuneStart() throws Exception {
        when(profileSetting.isValidTuneStart()).thenReturn(true);
        IUserDataService iuserDataService = mock(IUserDataService.class);
        when(iuserDataService.setTuneStart(
                new Bool(profileSetting.getTuneStart()))).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mAccount, "copyTuneStart", userDataService,profileSetting,stringBuilder);
    }

    /**
     * @brief Method to test copySportsAlertStatus.
     */
    @Test
    public void test_copyArtistAndSongAlertStatus() throws Exception {
        Whitebox.setInternalState(mAccount, "stringBuilder", stringBuilder);
        Whitebox.invokeMethod(mAccount, "copyArtistAndSongAlertStatus",profileSetting,stringBuilder,currentProfileAlert,statusCod);
    }

    /**
     * @brief Method to test copySportsAlertStatus.
     */
    @Test
    public void test_copySportsAlertStatus() throws Exception {
        Whitebox.invokeMethod(mAccount, "copySportsAlertStatus",userDataService,profileSetting,stringBuilder );
    }

    /**
     * @brief Method to test copyAllAlertStatus.
     */
    @Test
    public void test_copyAllAlertStatus() throws Exception {
        Whitebox.invokeMethod(mAccount, "copyAllAlertStatus", userDataService,profileSetting,stringBuilder);
    }

    /**
     * @brief Method to test copyArtistAndSongAlerts.
     */
    @Test
    public void test_copyArtistAndSongAlerts() throws Exception {
        Whitebox.invokeMethod(mAccount, "copyArtistAndSongAlerts", profileData,currentProfileAlert,statusCod);
    }

    /**
     * @brief Method to test copySportsAlerts.
     */
    @Test
    public void test_copySportsAlerts() throws Exception {
        Whitebox.invokeMethod(mAccount, "copySportsAlerts", profileData,userDataService);
    }

    /**
     * @brief Method to test copyPresets.
     */
    @Test
    public void test_copyPresets() throws Exception {
        Whitebox.invokeMethod(mAccount, "copyPresets",profileData,userDataService );
    }

    /**
     * @brief Method to test keepCurrentLog.
     */
    @Test
    public void test_keepCurrentLog() throws Exception {
        Whitebox.invokeMethod(mAccount, "keepCurrentLog",message);
    }

    /**
     * @brief Method to test createNewKey.
     */
    @Test
    public void test_createNewKey() throws Exception {
        Whitebox.invokeMethod(mAccount, "createNewKey", key);
    }

    /**
     * @brief Method to test onAccountLoaded.
     */
    @Test
    public void test_onAccountLoaded() throws Exception {
        mAccount.onAccountLoaded();
    }

    /**
     * @brief Method to test updateLanguageToEmma.
     */
    @Test
    public void test_updateLanguageToEmma() throws Exception {
        when(newConfig.getLocales()).thenReturn(mock(LocaleList.class));
        mAccount.updateLanguageToEmma(newConfig);
        mAccount.updateLanguageToEmma(null);
    }

}