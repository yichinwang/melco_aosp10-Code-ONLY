package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.floatThat;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Handler;
import android.text.TextUtils;
import android.util.ArraySet;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IVehicleInfo;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.PlayableItem;
import com.siriusxm.emma.generated.PresetType;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.ScalarSportsEventState;
import com.siriusxm.emma.generated.ScalarSportsEventType;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.VectorSportsAiring;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorStringType;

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
import java.util.ArrayList;
import java.util.List;

/**
 * @brief SiriusXM testing class file for Alert.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AlertTest.class, LogUtility.class,
        ServiceUtil.class,SiriusxmCommonInfo.class,SiriusxmServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class PresetTest {

    /**
     * Member variable for keeping the Alert instance
     */
    @InjectMocks
    private Preset mPreset;

    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the value of
     */
    @Mock
    SiriusxmCommonInfo siriusxmCommonInfo;

    /**
     * Variable to store the value of SiriusxmServiceManager
     */
    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    /**
     * Variable to store the value of ServiceManager
     */
    @Mock
    ServiceManager serviceManager;

    /**
     * Variable to store object of Handler.
     * For Tracking IDLE STATE
     */
    @Mock
    private Handler mTrackerHandler;

    /**
     * Variable to store object of Runnable.
     */
    @Mock
    private Runnable mTrackerRunnable;

    /**
     * Variable to store the value of SiriusxmChannelContent
     */
    @Mock
    SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Variable to store the value of SiriusxmPresetInfo
     */
    @Mock
    SiriusxmPresetInfo oldContent;

    /**
     * Variable to store the value of SiriusxmPresetInfo
     */
    @Mock
    SiriusxmPresetInfo newContent;

    /**
     * Variable to store the value of ProfileManager
     */
    @Mock
    ProfileManager mProfileManager;

    /**
     * Variable to store the value of SportsTeam
     */
    @Mock
    SportsTeam mSportsTeam;

    /**
     * Variable to store the value of SportsEvent
     */
    @Mock
    SportsEvent mSportsEvent;

    /**
     * Variable to store the value of PresetList
     */
    @Mock
    PresetList mPresetList;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        Whitebox.setInternalState(mPreset, "mLogUtility", mLogUtility);
        PowerMockito.mockStatic(ServiceUtil.class);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(siriusxmCommonInfo);
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
    }

    /**
     * Method to test
     */
    @Test
    public void test_storePreset() throws Exception {
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(serviceManager.getAudioPlayerService(audioPlayerService)).thenReturn(mock(ServiceStatus.class));
        mPreset.storePreset(1,1);
    }

    /**
     * Method to test
     */
    @Test
    public void test_getSiriusxmPreset() throws Exception {
        when(SiriusxmCommonInfo.getInstance().getCurrentState()).thenReturn(1);
        when(SiriusxmCommonInfo.getInstance().getValetMode()).thenReturn(false);
        when(SiriusxmCommonInfo.getInstance().getChannelListReady()).thenReturn(true);
        ServiceManager serviceManager = mock(ServiceManager.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(serviceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        when(ServiceUtil.getUserDataService(mPreset.getServiceManager())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        Presets presets = mock(Presets.class);
        when(presets.getKeys()).thenReturn(mock(VectorStringType.class));
        mPreset.getSiriusxmPreset();
    }

    /**
     * Method to test removeItemFromFavorite
     */
    @Test
    public void test_removeItemFromFavorite() throws Exception {
        Whitebox.invokeMethod(mPreset, "removeItemFromFavorite", 0L);
    }

    /**
     * Method to test deletePreset
     */
    @Test
    public void test_deletePreset2() throws Exception {
        Presets presets = mock(Presets.class);
        VectorStringType keys = mock(VectorStringType.class);
        when(presets.getKeys()).thenReturn(keys);
        PresetType presetType = mock(PresetType.class);
        when(presets.getType(any())).thenReturn(presetType);
        mPreset.deletePreset(1,presets);
    }

    /**
     * Method to test deletePreset
     */
    @Test
    public void test_deletePreset() throws Exception {
//        PowerMockito.mockStatic(ServiceUtil.class);
//        IUserDataService userDataService = mock(IUserDataService.class);
//        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
//        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
//        String[] parsedKey = mock(String[].class);
//        when(TextUtils.split(any(),"")).thenReturn(parsedKey);
        ServiceManager serviceManager = mock(ServiceManager.class);
        when(serviceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        mPreset.deletePreset(1);
    }

    /**
     * Method to test tunePreset
     */
    @Test
    public void test_tunePreset() throws Exception {
        IUserDataService userDataService = mock(IUserDataService.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mock(SiriusxmCommonInfo.class));
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        mPreset.tunePreset(1,true);
        mPreset.tunePreset(1,false);
    }

    /**
     * Method to test getIndexFromKey
     */
    @Test
    public void test_getIndexFromKey() throws Exception {
        mPreset.getIndexFromKey("key-");
    }

    /**
     * Method to test getBankFromKey
     */
    @Test
    public void test_getBankFromKey() throws Exception {
        mPreset.getBankFromKey("key");
    }

    /**
     * Method to test deletePresetsWithAccount
     */
    @Test
    public void test_deletePresetsWithAccount() throws Exception {
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        Presets presets = mock(Presets.class);
        when(presets.getKeys()).thenReturn(mock(VectorStringType.class));
        mPreset.deletePresetsWithAccount(1);
    }

        /**
     * Method to test deleteAllPresets
     */
    @Test
    public void test_deleteAllPresets() throws Exception {
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.clearPresets()).thenReturn(mock(StatusCode.class));
        when(userDataService.clearPresets().isSuccessful()).thenReturn(true);
        mPreset.deleteAllPresets();
    }

    /**
     * Method to test tune
     */
    @Test
    public void test_tune() throws Exception {
        Whitebox.setInternalState(mPreset,"mTrackerHandler", (Object[]) null);
        mPreset.tune(1,true);
        Whitebox.setInternalState(mPreset,"mTrackerHandler",mTrackerHandler);
        mPreset.tune(1,true);
        Whitebox.setInternalState(mPreset,"mTrackerRunnable",mTrackerRunnable);
        mPreset.tune(1,true);
        Whitebox.setInternalState(mPreset,"mTrackerRunnable", (Object[]) null);
        mPreset.tune(1,true);
        when(SiriusxmCommonInfo.getInstance().getIsCurrentSource()).thenReturn(true);
        mPreset.tune(1,true);
        when(SiriusxmCommonInfo.getInstance().getIsCurrentSource()).thenReturn(false);
        mPreset.tune(1,true);

    }

    /**
     * Method to test cancelTimerTracker
     */
    @Test
    public void test_cancelTimerTracker() throws Exception {
        mPreset.cancelTimerTracker();
    }

    /**
     * Method to test getcounterValue
     */
    @Test
    public void test_getcounterValue() throws Exception {
        Presets presests = mock(Presets.class);
        VectorStringType vectorStringType = mock(VectorStringType.class);
        mPreset.getcounterValue(presests,1,vectorStringType,1);
    }

    /**
     * Method to test updateCloudPreset
     */
    @Test
    public void test_updateCloudPreset() throws Exception {
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(mock(ProfileManager.class));
        mPreset.updateCloudPreset();
    }

    /**
     * Method to test setPreset
     */
    @Test
    public void test_setPreset() throws Exception {
        StringType stringType = new StringType();
        mPreset.setPreset(stringType);
    }

    /**
     * Method to test updatePresetSportsTeamAvailability
     */
    @Test
    public void test_updatePresetSportsTeamAvailability() {
        IUserDataService userDataService = mock(IUserDataService.class);
        ServiceManager serviceManager = mock(ServiceManager.class);
        when(serviceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        mPreset.updatePresetSportsTeamAvailability();
    }

    /**
     * Method to test
     */
    @Test
    public void test_tuneValetpreset() throws Exception {
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(mock(ProfileManager.class));
        mPreset.tuneValetpreset(1,true);
    }

    /**
     * Method to test delete
     */
    @Test
    public void test_delete() throws Exception {
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getPresets(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getPresets(any()).isSuccessful()).thenReturn(true);
        Presets presets = mock(Presets.class);
        when(presets.getKeys()).thenReturn(mock(VectorStringType.class));
        when(SiriusxmCommonInfo.getInstance().getValetMode()).thenReturn(true);
        mPreset.delete(1);

        when(SiriusxmCommonInfo.getInstance().getValetMode()).thenReturn(false);
        when(presets.getKeys()).thenReturn(mock(VectorStringType.class));
        mPreset.delete(1);
    }

    /**
     * Method to test getValetPreset
     */
    @Test
    public void test_getValetPreset() throws Exception {
        when(SiriusxmCommonInfo.getInstance()).thenReturn(siriusxmCommonInfo);
        when(SiriusxmCommonInfo.getInstance().getCurrentState()).thenReturn(SiriusxmConstants.ServiceState.READY);
        when(SiriusxmCommonInfo.getInstance().getPresetIsDefault()).thenReturn(SxmConstants.DefaultPreset.TRUE);
        when(SiriusxmServiceManager.getInstance()
                .getProfileManager()).thenReturn(mock(ProfileManager.class));
        when(ServiceUtil.getUserDataService(any())).thenReturn(mock(IUserDataService.class));
        LiveChannel channel = mock(LiveChannel.class);
        when(ServiceUtil.getUserDataService(any())
                .getChannelByChannelSid(new UInt(any()), channel).isSuccessful()).thenReturn(true);
        mPreset.getValetPreset();
        when(SiriusxmCommonInfo.getInstance().getCurrentState()).thenReturn(SiriusxmConstants.ServiceState.STOPPED);
        when(SiriusxmCommonInfo.getInstance().getPresetIsDefault()).thenReturn(SxmConstants.DefaultPreset.FALSE);
        mPreset.getValetPreset();
    }

    /**
     * Method to test setLiveChannel
     */
    @Test
    public void test_setLiveChannel() throws Exception {
        StringType key = mock(StringType.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(mock(IAudioPlayerService.class));
        when(serviceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        Whitebox.invokeMethod(mPreset, "setLiveChannel", key);
    }

    /**
     * Method to test notifyPreset
     */
    @Test
    public void test_notifyPreset() throws Exception {
        Whitebox.invokeMethod(mPreset, "notifyPreset", true);
    }

    /**
     * Method to test checkAvailability
     */
    @Test
    public void test_checkAvailability() throws Exception {
        Whitebox.invokeMethod(mPreset, "checkAvailability",mSiriusxmChannelContent );
    }

    /**
     * Method to test compareItemContent
     */
    @Test
    public void test_compareItemContent() throws Exception {
        Whitebox.invokeMethod(mPreset, "compareItemContent", oldContent,newContent);
    }

    /**
     * Method to test setDefaultStatus
     */
    @Test
    public void test_setDefaultStatus() throws Exception {
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(mock(ProfileManager.class));
        Whitebox.invokeMethod(mPreset, "setDefaultStatus");
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(null);
        Whitebox.invokeMethod(mPreset, "setDefaultStatus");
    }

    /**
     * Method to test getSportsEventForValet
     */
    @Test
    public void test_getSportsEventForValet() throws Exception {
        Whitebox.invokeMethod(mPreset, "getSportsEventForValet", mSportsTeam, true);
    }

    /**
     * Method to test removePreset
     */
    @Test
    public void test_removePreset() throws Exception {
        StringType stringType = mock(StringType.class);
        IVehicleInfo.PresetInfo presetInfo = mock(IVehicleInfo.PresetInfo.class);
        Whitebox.invokeMethod(mPreset, "removePreset", stringType);
    }

    /**
     * Method to test canTuneSportsEvent
     */
    @Test
    public void test_canTuneSportsEvent() throws Exception {
//        StringBuilder stringBuilder = mock(StringBuilder.class);
//        Status airingStatus = mock(Status.class);
//        VectorSportsAiring airings = mock(VectorSportsAiring.class);
//        when(mSportsEvent.getAirings(any())).thenReturn(mock(Status.class));
//        when(stringBuilder.append(" VAiring[").append(airingStatus.toString())
//                .append(",").append(airings.size()).append("]")).thenReturn(mock(StringBuilder.class));
        Whitebox.invokeMethod(mPreset, "canTuneSportsEvent", mSportsEvent);
    }

    /**
     * Method to test getActiveSportsTeamsIds
     */
    @Test
    public void test_getActiveSportsTeamsIds() throws Exception {
        AsyncResult<ArraySet> arraySetAsyncResult = mock(AsyncResult.class);
        ISportsService sportsService = mock(ISportsService.class);
        VectorSportsEvent vectorSportsEvent = mock(VectorSportsEvent.class);
        when(ServiceUtil.getSportsService(any())).thenReturn(mock(ISportsService.class));
        when(sportsService.getSportsLiveEventListAsync(vectorSportsEvent)).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(mPreset, "getActiveSportsTeamsIds", arraySetAsyncResult);
    }

    /**
     * Method to test getSportsTeamIds
     */
    @Test
    public void test_getSportsTeamIds() throws Exception {
        AsyncResult<String> callBack = mock(AsyncResult.class);
        when(mSportsEvent.state()).thenReturn(mock(ScalarSportsEventState.class));
        when(mSportsEvent.state().get()).thenReturn(mock(SportsEventState.class));
        Whitebox.invokeMethod(mPreset, "getSportsTeamIds", mSportsEvent, true, callBack,true);
        when(mSportsEvent.state().get()).thenReturn(SportsEventState.InProgress);
        Whitebox.invokeMethod(mPreset, "getSportsTeamIds", mSportsEvent, true, callBack,true);
        Whitebox.invokeMethod(mPreset, "getSportsTeamIds", mSportsEvent, false, callBack,true);
    }

    /**
     * Method to test handleChannelsAndTeams
     */
    @Test
    public void test_handleChannelsAndTeams() throws Exception {
        StringType key = mock(StringType.class);
        Presets presets = mock(Presets.class);
        ArrayList<PlayableItem> playableItems = mock(ArrayList.class);
        ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos = mock(ArrayList.class);
        ArraySet activeTeamKeys = mock(ArraySet.class);
        Whitebox.invokeMethod(mPreset, "handleChannelsAndTeams", key, presets, playableItems, siriusxmPresetInfos,activeTeamKeys);
    }

    /**
     * Method to test getSiriusPresetData
     */
    @Test
    public void test_getSiriusPresetData() throws Exception {
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(mock(ProfileManager.class));
        Whitebox.invokeMethod(mPreset, "getSiriusPresetData");
    }

    /**
     * Method to test convertToPreset
     */
    @Test
    public void test_convertToPreset() throws Exception {
        when(mPresetList.getId()).thenReturn(mock(StationIdInfo.class));
        when(mPresetList.getChannelContent()).thenReturn(mock(SiriusxmChannelContent.class));
        SiriusxmChannelContent sxmChannelContent = mock(SiriusxmChannelContent.class);
        when(sxmChannelContent.getContentType()).thenReturn(SiriusxmConstants.ChannelType.SPORTS);
        Whitebox.invokeMethod(mPreset, "convertToPreset", mPresetList);
    }

    /**
     * Method to test handleChannelTypes
     */
    @Test
    public void test_handleChannelTypes() throws Exception {
        StringType key = mock(StringType.class);
        Presets presets = mock(Presets.class);
        ArrayList<PlayableItem> playableItems = mock(ArrayList.class);
        ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos = mock(ArrayList.class);
        ArraySet activeTeamKeys = mock(ArraySet.class);
        when(presets.getType(key)).thenReturn(mock(PresetType.class));
        Whitebox.invokeMethod(mPreset, "handleChannelTypes", key,presets, playableItems, siriusxmPresetInfos, activeTeamKeys);
    }
}