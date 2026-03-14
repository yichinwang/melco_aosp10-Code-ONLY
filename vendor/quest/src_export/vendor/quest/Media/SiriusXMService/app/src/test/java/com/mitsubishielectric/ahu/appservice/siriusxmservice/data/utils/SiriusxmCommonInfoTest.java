/*
 * @file      SiriusxmCommonInfoTest.java
 * @brief     SiriusXM common info testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.res.XmlResourceParser;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.DateTime;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorUnsignedChar;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;


/**
 * @brief Junit Test class for SiriusxmCommonInfo.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceManager.class, ESystemState.class, com.siriusxm.emma.generated.ChannelInfo.class, SiriusxmServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmCommonInfoTest {

    /**
     * Member variable for keeping the ChannelInfo instance
     */
    @Mock
    ChannelInfo mCurrentChannelInfo;

    /**
     * Member variable for keeping the ChannelData instanceSiriusxmServiceManagerTest.java
     */
    @Mock
    ChannelData mChannelData;

    /**
     * Member variable for keeping the LiveProgress instance
     */
    @Mock
    LiveProgress mLiveProgress;

    /**
     * Member variable for keeping the Map pxpCategoryLogoList
     */
    @Mock
    Map<String, String> pxpCategoryLogoList;

    /**
     * Member variable for keeping the UserNotification instance
     */
    @Mock
    UserNotification mCurrentNotificationMessage;

    /**
     * Member variable for keeping list of mChannelInfoList instance
     */
    @Mock
    ArrayList<ChannelInfo> mChannelInfoList;

    /**
     * Member variable for keeping list of mImageSetList instance
     */
    @Mock
    ArrayList<ImageSet> mImageSetList;

    /**
     * Member variable for keeping list of mMetadataInfo instance
     */
    @Mock
    MetadataInfo mMetadataInfo;

    /**
     * Member variable for keeping list of SportsEvent instance
     */
    @Mock
    SportsEvent sportsEvent;

    /**
     * Member variable for keeping list of DateTime instance
     */
    @Mock
    DateTime dateTime;

    /**
     * Member variable for keeping list of mCategoryMap instance
     */
    @Mock
    Map<String, Category> mCategoryMap;

    /**
     * Member variable for keeping list of mSuperCategoryMap instance
     */
    @Mock
    Map<String, SuperCategory> mSuperCategoryMap;

    /**
     * Member variable for keeping list of VectorSportsEvent instance
     */
    @Mock
    VectorSportsEvent mSportsEvents;

    /**
     * Member variable for keeping list of LiveChannel instance
     */
    @Mock
    LiveChannel liveChannel;

    /**
     * Member variable for keeping AtomicLong instance
     */
    @Mock
    AtomicLong mFencingToken;

    /**
     * Member variable for keeping SiriusxmPresetInfo array instance
     */
    @Mock
    ArrayList<SiriusxmPresetInfo> mPreviousPresetinfo;

    /**
     * Member variable for keeping ESystemState instance
     */
    @Mock
    ESystemState eSystemState;

    /**
     * Member variable for keeping list of ServiceManager instance
     */
    @Mock
    ServiceManager serviceManager;

    /**
     * Member variable for keeping list of Banner instance
     */
    @Mock
    Banner banner;

    /**
     * Member variable for keeping the SiriusxmCommonInfo instance
     */
    @InjectMocks
    SiriusxmCommonInfo mSiriusxmCommonInfo = SiriusxmCommonInfo.getInstance();

    /**
     * Member variable for keeping list of SportsEvent instance
     */
    @Mock SportsEvent mSportsEvent;

    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    @Mock
    Context mContext;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mPreviousPresetinfo = new ArrayList<SiriusxmPresetInfo>();
        mChannelInfoList = new ArrayList<ChannelInfo>();
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
        when(SiriusxmServiceManager.getInstance().getContext()).thenReturn(mContext);
    }

    /**
     * @brief Method to test getParkingStatus.
     */
    @Test
    public void testGetParkingStatus() throws Exception {
        mSiriusxmCommonInfo.setParkingStatus(false);
        boolean result = mSiriusxmCommonInfo.getParkingStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        SiriusxmCommonInfo result = SiriusxmCommonInfo.getInstance();
        Assert.assertEquals(mSiriusxmCommonInfo, result);
    }

    /**
     * @brief Method to test setIsBlockExplicit.
     */
    @Test
    public void testIsBlockExplicit() throws Exception {
        mSiriusxmCommonInfo.setIsBlockExplicit(false);
        Boolean result = mSiriusxmCommonInfo.isBlockExplicit();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getCurrentChannelInfo.
     */
    @Test
    public void testSetCurrentChannelInfo() throws Exception {
        ChannelInfo actual = new ChannelInfo();
        mSiriusxmCommonInfo.setCurrentChannelInfo(actual);
        ChannelInfo result = mSiriusxmCommonInfo.getCurrentChannelInfo();
        Assert.assertEquals(result, actual);
    }

    /**
     * @brief Method to test getCurrentChannelInfo.
     */
    @Test
    public void testGetCurrentChannelInfo() throws Exception {
        ChannelInfo result = mSiriusxmCommonInfo.getCurrentChannelInfo();
        Assert.assertEquals(mCurrentChannelInfo, result);
    }

    /**
     * @brief Method to test getChannelInfoList.
     */
    @Test
    public void testGetChannelInfoList() throws Exception {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfoArrayList.add(channelInfo);
        TestUtils.setFieldValue("mChannelInfoList", mSiriusxmCommonInfo, channelInfoArrayList);
        Assert.assertEquals(channelInfoArrayList, mSiriusxmCommonInfo.getChannelInfoList());
    }

    /**
     * @brief Method to test get preset Index.
     */
    @Test
    public void testGetPresetIndex() throws Exception {
        mSiriusxmCommonInfo.setPresetIndex(1);
        int result = mSiriusxmCommonInfo.getPresetIndex();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test isDiagTuneRequest
     */
    @Test
    public void test_isDiagTuneRequest() throws Exception {
        mSiriusxmCommonInfo.isDiagTuneRequest();
    }

    /**
     * @brief Method to test saveImageAndGetUri
     */
    @Test
    public void test_saveImageAndGetUri() throws Exception {
        ProviderInfo info = PowerMockito.mock(ProviderInfo.class);
        VectorUnsignedChar imageData = mock(VectorUnsignedChar.class);
        when(SiriusxmServiceManager.getInstance()).thenReturn(mock(SiriusxmServiceManager.class));
        when(SiriusxmServiceManager.getInstance().getContext()).thenReturn(mContext);
        when(info.loadXmlMetaData(any(),any())).thenReturn(mock(XmlResourceParser.class));
        when(mContext.getPackageManager()).thenReturn(mock(PackageManager.class));
        when(mContext.getPackageManager()
                        .resolveContentProvider(any(),anyInt())).thenReturn(mock(ProviderInfo.class));
        mSiriusxmCommonInfo.saveImageAndGetUri(imageData,"","");
    }

    /**
     * @brief Method to test getChannelInfoList.
     */
    @Test
    public void testSetChannelInfoList() throws Exception {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        mSiriusxmCommonInfo.setChannelInfoList(channelInfoArrayList);
        ArrayList<ChannelInfo> result = mSiriusxmCommonInfo.getChannelInfoList();
        Assert.assertEquals(channelInfoArrayList, result);
    }

    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetImageSetList() throws Exception {
        ArrayList<ImageSet> imageSetArrayList = new ArrayList<>();
        mSiriusxmCommonInfo.setImageSetList(imageSetArrayList);
        ArrayList<ImageSet> result = mSiriusxmCommonInfo.getImageSetList();
        Assert.assertEquals(imageSetArrayList, result);
    }

    /**
     * @brief Method to test getMetadataInfo.
     */
    @Test
    public void testGetMetadataInfo() throws Exception {
        MetadataInfo result = mSiriusxmCommonInfo.getMetadataInfo();
        Assert.assertEquals(mMetadataInfo, result);
    }

    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetMetadataInfo() throws Exception {
        MetadataInfo metadataInfo = new MetadataInfo();
        mSiriusxmCommonInfo.setMetadataInfo(metadataInfo);
        MetadataInfo result = mSiriusxmCommonInfo.getMetadataInfo();
        Assert.assertEquals(metadataInfo, result);
    }

    /**
     * @brief Method to test getMetadataInfo.
     */
    @Test
    public void testGetSportsEvents() throws Exception {
        VectorSportsEvent result = mSiriusxmCommonInfo.getSportsEvents();
        Assert.assertEquals(mSportsEvents, result);
    }

    /**
     * @brief Method to test setIsBaselineInitiated
     */
    @Test
    public void test_setIsBaselineInitiated() throws Exception {
        mSiriusxmCommonInfo.setIsBaselineInitiated(true);
    }

    /**
     * @brief Method to test setChannelListReady
     */
    @Test
    public void test_setChannelListReady() throws Exception {
        mSiriusxmCommonInfo.setChannelListReady(true);
    }

    /**
     * @brief Method to test getLogUtility
     */
    @Test
    public void test_getLogUtility() throws Exception {
        mSiriusxmCommonInfo.getLogUtility();
    }

    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetSportsEvents() throws Exception {
        VectorSportsEvent expected = mSportsEvents;
        mSiriusxmCommonInfo.setSportsEvents(mSportsEvents);
        VectorSportsEvent result = mSiriusxmCommonInfo.getSportsEvents();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getMetadataInfo.
     */
    @Test
    public void testGetCurrentChannelIndex() throws Exception {
        mSiriusxmCommonInfo.setCurrentChannelIndex(-1);
        int result = mSiriusxmCommonInfo.getCurrentChannelIndex();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetCurrentChannelIndex() throws Exception {
        int expected = -1;
        mSiriusxmCommonInfo.setCurrentChannelIndex(-1);
        int result = mSiriusxmCommonInfo.getCurrentChannelIndex();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getMetadataInfo.
     */
    @Test
    public void testGetCurrentState() throws Exception {
        int result = mSiriusxmCommonInfo.getCurrentState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetCurrentState() throws Exception {
        int expected = 1;
        mSiriusxmCommonInfo.setCurrentState(1);
        int result = mSiriusxmCommonInfo.getCurrentState();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetPlayState() throws Exception {
        int expected = 1;
        mSiriusxmCommonInfo.setPlayState(1);
        int result = mSiriusxmCommonInfo.getPlayState();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getChannelListLogoState.
     */
    @Test
    public void testsetChannelListLogoState() throws Exception {
        int expected = 1;
        mSiriusxmCommonInfo.setChannelListLogoState(1);
        int result = mSiriusxmCommonInfo.getChannelListLogoState();
        Assert.assertEquals(expected, result);
    }
    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetLastSeekRequest() throws Exception {
        int expected = 1;
        mSiriusxmCommonInfo.setLastSeekRequest(1);
        int result = mSiriusxmCommonInfo.getLastSeekRequest();
        Assert.assertEquals(expected, result);
    }
    /**
     * @brief Method to test getImageSetList.
     */
    @Test
    public void testSetAudioAvailable() throws Exception {
        boolean expected = false;
        mSiriusxmCommonInfo.setAudioAvailable(false);
        boolean result = mSiriusxmCommonInfo.isAudioAvailable();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test Increment and get fencing token.
     */
    @Test
    public void testIncrementAndGetFencingToken() throws Exception {
        mSiriusxmCommonInfo.incrementAndGetFencingToken();
        long result = mFencingToken.addAndGet(1);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to Get Fencing Token.
     */
    @Test
    public void testGetFencingToken() throws Exception {
        mSiriusxmCommonInfo.getFencingToken();
        long result = mFencingToken.get();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to Get Current Notification Message.
     */
    @Test
    public void testGetCurrentNotificationMessage() throws Exception {
        mSiriusxmCommonInfo.getCurrentNotificationMessage();
        UserNotification result = mCurrentNotificationMessage;
        Assert.assertEquals(mCurrentNotificationMessage, result);
    }

    /**
     * @brief Method to set Current Notification Message.
     */
    @Test
    public void testSetCurrentNotificationMessage() throws Exception {
        mSiriusxmCommonInfo.setCurrentNotificationMessage(mCurrentNotificationMessage);
    }

    /**
     * @brief Method to set Signal availability true.
     */
    @Test
    public void testSetSignalAvailableTrue() throws Exception {
        mSiriusxmCommonInfo.setSignalAvailable(true);
    }

    /**
     * @brief Method to set Signal availability false.
     */
    @Test
    public void testSetSignalAvailableFalse() throws Exception {
        mSiriusxmCommonInfo.setSignalAvailable(false);
    }

    /**
     * @brief Method to test IsSignalAvailable.
     */
    @Test
    public void testIsSignalAvailable() throws Exception {
        mSiriusxmCommonInfo.isSignalAvailable();
        Boolean result = mSiriusxmCommonInfo.isSignalAvailable();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test set preset Index.
     */
    @Test
    public void testSetPresetIndex() throws Exception {
        mSiriusxmCommonInfo.setPresetIndex(1);
    }

    /**
     * @brief Method to test setIsBlockExplicit.
     */
    @Test
    public void testSetIsBlockExplicit() throws Exception {
        mSiriusxmCommonInfo.setIsBlockExplicit(true);
    }

    /**
     * @brief Method to test SetLiveProgress.
     */
    @Test
    public void testSetLiveProgress() throws Exception {
        mSiriusxmCommonInfo.setLiveProgress(mLiveProgress);
    }

    /**
     * @brief Method to test getLiveProgress.
     */
    @Test
    public void testGetLiveProgress() throws Exception {
        mSiriusxmCommonInfo.getLiveProgress();
        LiveProgress result = mSiriusxmCommonInfo.getLiveProgress();
        Assert.assertEquals(mLiveProgress, result);
    }

    /**
     * @brief Method to test setLoadingStateInfo.
     */
    @Test
    public void testSetLoadingStateInfo() throws Exception {
        mSiriusxmCommonInfo.setLoadingStateInfo(mChannelData);
    }

    /**
     * @brief Method to test getLoadingStateInfo.
     */
    @Test
    public void testGetLoadingStateInfo() throws Exception {
        mSiriusxmCommonInfo.getLoadingStateInfo();
        ChannelData result = mSiriusxmCommonInfo.getLoadingStateInfo();
        Assert.assertEquals(mChannelData, result);
    }

    /**
     * @brief Method to test setParkingStatus.
     */
    @Test
    public void testSetParkingStatus() throws Exception {
        mSiriusxmCommonInfo.setParkingStatus(true);
    }

    /**
     * @brief Method to test getMuteStatus.
     */
    @Test
    public void testGetMuteStatus() throws Exception {
        mSiriusxmCommonInfo.getMuteStatus();
        int result = mSiriusxmCommonInfo.getMuteStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setMuteState.
     */
    @Test
    public void testSetMuteState() throws Exception {
        mSiriusxmCommonInfo.setMuteState(1);

    }

    /**
     * @brief Method to test getUserDataResetStatus.
     */
    @Test
    public void testgetUserDataResetStatus() throws Exception {
        mSiriusxmCommonInfo.getUserDataResetStatus();
        int result = mSiriusxmCommonInfo.getUserDataResetStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test startMetadataUpdate.
     */
    @Test
    public void testStartMetadataUpdate() throws Exception {
        mSiriusxmCommonInfo.startMetadataUpdate(1);

    }

    /**
     * @brief Method to test getDirectTuneChannel.
     */
    @Test
    public void testSetDirectTuneChannel() throws Exception {
        mSiriusxmCommonInfo.getDirectTuneChannel();
        int result = mSiriusxmCommonInfo.getUserDataResetStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test stopMetadataUpdate.
     */
    @Test
    public void testStopMetadataUpdate() throws Exception {
        mSiriusxmCommonInfo.stopMetadataUpdate();

    }

    /**
     * @brief Method to test setUserDataResetStatus.
     */
    @Test
    public void testSetUserDataResetStatus() throws Exception {
        mSiriusxmCommonInfo.setUserDataResetStatus(1);

    }

    /**
     * @brief Method to test setCallStatus.
     */
    @Test
    public void testSetCallStatus() throws Exception {
        mSiriusxmCommonInfo.setCallStatus(false);
    }

    /**
     * @brief Method to test getUpsellStatusForLiveChannel.
     */
    @Test
    public void testGetUpsellStatusForLiveChannel() throws Exception {
        mSiriusxmCommonInfo.getUpsellStatusForLiveChannel(liveChannel);
    }

    /**
     * @brief Method to test getCurrentUpdatedChannelIndex.
     */
    @Test
    public void testGetCurrentUpdatedChannelIndex() throws Exception {

        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfoArrayList.add(channelInfo);
        TestUtils.setFieldValue("mChannelInfoList", mSiriusxmCommonInfo, channelInfoArrayList);
        Assert.assertEquals(channelInfoArrayList, mSiriusxmCommonInfo.getChannelInfoList());


        ChannelInfo result = mSiriusxmCommonInfo.getCurrentChannelInfo();
        Assert.assertEquals(mCurrentChannelInfo, result);
        mSiriusxmCommonInfo.getCurrentUpdatedChannelIndex();



    }

    /**
     * @brief Method to test getPresetIsDefault.
     */
    @Test
    public void testGetPresetIsDefault() throws Exception {
        mSiriusxmCommonInfo.getPresetIsDefault();
        int result = mSiriusxmCommonInfo.getPresetIsDefault();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test setPresetIsDefault.
     */
    @Test
    public void testSetPresetIsDefault() throws Exception {
        mSiriusxmCommonInfo.setPresetIsDefault(1);
    }

    /**
     * @brief Method to test shouldNotifyUartOff.
     */
    @Test
    public void testShouldNotifyUartOff() throws Exception {
        mSiriusxmCommonInfo.shouldNotifyUartOff();
        Boolean result = mSiriusxmCommonInfo.shouldNotifyUartOff();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test setShouldNotifyUartOff.
     */
    @Test
    public void testSetShouldNotifyUartOff() throws Exception {
        mSiriusxmCommonInfo.setShouldNotifyUartOff(true);
    }

    /**
     * @brief Method to test shouldNotifyUartOn.
     */
    @Test
    public void testShouldNotifyUartOn() throws Exception {
        mSiriusxmCommonInfo.shouldNotifyUartOn();
        Boolean result = mSiriusxmCommonInfo.shouldNotifyUartOn();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test setShouldNotifyUartOn.
     */
    @Test
    public void testSetShouldNotifyUartOn() throws Exception {
        mSiriusxmCommonInfo.setShouldNotifyUartOn(true);
    }

    /**
     * @brief Method to test getUartConnectionStatus.
     */
    @Test
    public void testGetUartConnectionStatus() throws Exception {
        mSiriusxmCommonInfo.getUartConnectionStatus();
        Boolean result = mSiriusxmCommonInfo.getUartConnectionStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test setUartConnectionStatus.
     */
    @Test
    public void testSetUartConnectionStatus() throws Exception {
        mSiriusxmCommonInfo.setUartConnectionStatus(false);
    }

    /**
     * @brief Method to test setSubscriptionStatus.
     */
    @Test
    public void testSetSubscriptionStatus() throws Exception {
        mSiriusxmCommonInfo.setSubscriptionStatus(1);
    }

    /**
     * @brief Method to test getSubscriptionStatus.
     */
    @Test
    public void testGetSubscriptionStatus() throws Exception {
        mSiriusxmCommonInfo.setSubscriptionStatus(1);
        int result = mSiriusxmCommonInfo.getSubscriptionStatus();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test setAntennaAvailable.
     */
    @Test
    public void testSetAntennaAvailable() throws Exception {
        mSiriusxmCommonInfo.setAntennaAvailable(true);
    }

    /**
     * @brief Method to test isAntennaAvailable.
     */
    @Test
    public void testIsAntennaAvailable() throws Exception {
        mSiriusxmCommonInfo.isAntennaAvailable();
        Boolean result = mSiriusxmCommonInfo.isAntennaAvailable();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test setIsCurrentSource.
     */
    @Test
    public void testSetIsCurrentSource() throws Exception {
        mSiriusxmCommonInfo.setIsCurrentSource(true);
    }

    /**
     * @brief Method to test isPresetTune.
     */
    @Test
    public void testIsPresetTune() throws Exception {
        mSiriusxmCommonInfo.isPresetTune();
        Boolean result = mSiriusxmCommonInfo.isPresetTune();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test setIsPresetTune.
     */
    @Test
    public void testSetIsPresetTune() throws Exception {
        mSiriusxmCommonInfo.setIsPresetTune();
    }

    /**
     * @brief Method to test getIsCurrentSource
     */
    @Test
    public void test_getIsCurrentSource() throws Exception {
        mSiriusxmCommonInfo.getIsCurrentSource();
    }

    /**
     * @brief Method to test getChannelListCountId
     */
    @Test
    public void test_getChannelListCountId() throws Exception {
        mSiriusxmCommonInfo.getChannelListCountId();
    }

    /**
     * @brief Method to test getStartUpStatus
     */
    @Test
    public void test_getStartUpStatus() throws Exception {
        mSiriusxmCommonInfo.getStartUpStatus();
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelString() throws Exception {
        mSiriusxmCommonInfo.getVehicleModelString();
    }
    /**
     * @brief Method to test getBaselineInitiated.
     */
    @Test
    public void testGetBaselineInitiated() throws Exception {
        mSiriusxmCommonInfo.getBaselineInitiated();
        Boolean result = mSiriusxmCommonInfo.getBaselineInitiated();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test getAudioRepetition
     */
    @Test
    public void test_getAudioRepetition() throws Exception {
        mSiriusxmCommonInfo.getAudioRepetition();
    }

    /**
     * @brief Method to test setOemId
     */
    @Test
    public void test_setOemId() throws Exception {
        mSiriusxmCommonInfo.setOemId("");
    }

    /**
     * @brief Method to test isOnAppStop
     */
    @Test
    public void test_isOnAppStop() throws Exception {
        mSiriusxmCommonInfo.isOnAppStop();

    }

    /**
     * @brief Method to test getOemId
     */
    @Test
    public void test_getOemId() throws Exception {
        mSiriusxmCommonInfo.getOemId();
    }

    /**
     * @brief Method to test getChannelTunedStatus
     */
    @Test
    public void test_getChannelTunedStatus() throws Exception {
        mSiriusxmCommonInfo.getChannelTunedStatus();
    }

    /**
     * @brief Method to test setChannelTunedStatus
     */
    @Test
    public void test_setChannelTunedStatus() throws Exception {
        mSiriusxmCommonInfo.setChannelTunedStatus(true);
    }

    /**
     * @brief Method to test setAppStartStatus
     */
    @Test
    public void test_setAppStartStatus() throws Exception {
        mSiriusxmCommonInfo.setAppStartStatus(true);
    }

    /**
     * @brief Method to test clearIsPresetTune.
     */
    @Test
    public void testClearIsPresetTune() throws Exception {
        mSiriusxmCommonInfo.clearIsPresetTune();
    }

    /**
     * @brief Method to test setReplayToggleState.
     */
    @Test
    public void testSetReplayToggleState() throws Exception {
        mSiriusxmCommonInfo.setReplayToggleState(true);

    }

    /**
     * @brief Method to test getReplayToggleState.
     */
    @Test
    public void testGetReplayToggleState() throws Exception {
        mSiriusxmCommonInfo.getReplayToggleState();
        Boolean result = mSiriusxmCommonInfo.getReplayToggleState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test getChannelListReady.
     */
    @Test
    public void testGetChannelListReady() throws Exception {
        mSiriusxmCommonInfo.getChannelListReady();
        Boolean result = mSiriusxmCommonInfo.getChannelListReady();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test setSportsBannnerList.
     */
    @Test
    public void test_setSportsBannerList() throws Exception {
        List<ChannelInfo> channelInfoList = new ArrayList<>();
        mSiriusxmCommonInfo.setSportsBannnerList(channelInfoList);
        List<ChannelInfo> resultList = mSiriusxmCommonInfo.getSportsBannerList();
        Assert.assertEquals(channelInfoList, resultList);
    }

    /**
     * @brief Method to test getSportsBannerList.
     */
    @Test
    public void test_getSportsBannerList() throws Exception {
        ArrayList<ChannelInfo> channelInfoArrayList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfoArrayList.add(channelInfo);
        TestUtils.setFieldValue("mSportsBannerList", mSiriusxmCommonInfo, channelInfoArrayList);
        Assert.assertEquals(channelInfoArrayList, mSiriusxmCommonInfo.getSportsBannerList());
    }

    /**
     * @brief Method to test getBannerForSportsEvent.
     */
    @Test
    public void testGetBannerForSportsEvent() {
        mSiriusxmCommonInfo.getBannerForSportsEvent(sportsEvent);
    }

    /**
     * @brief Method to test getBannerForLiveChannel.
     */
    @Test
    public void testGetBannerForLiveChannel() {
         mSiriusxmCommonInfo.getBannerForLiveChannel(liveChannel);
    }

    /**
     * @brief Method to test setSkipAllowedStatus.
     */
    @Test
    public void testSetSkipAllowedStatus() {
        mSiriusxmCommonInfo.setSkipAllowedStatus(true,false);
    }

    /**
     * @brief Method to test getPxpCategoryLogo.
     */
    @Test
    public void testGetPxpCategoryLogo() {
        mSiriusxmCommonInfo.getPxpCategoryLogo(null);
    }

    /**
     * @brief Method to test setSoundState.
     */
    @Test
    public void testSetSoundState() {
        mSiriusxmCommonInfo.setSoundState(true);
    }

    /**
     * @brief Method to test getSoundState.
     */
    @Test
    public void testGetSoundState() {
        Boolean result = mSiriusxmCommonInfo.getSoundState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test setAccountId.
     */
    @Test
    public void testSetAccountId() {
        mSiriusxmCommonInfo.setAccountId(1);
    }

    /**
     * @brief Method to test getAccountId.
     */
    @Test
    public void testGetAccountId() {
        int result = mSiriusxmCommonInfo.getAccountId();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test setVehicleModelString.
     */
    @Test
    public void testSetVehicleModelString() {
        mSiriusxmCommonInfo.setVehicleModelString("");
    }

    /**
     * @brief Method to test setAudioRepetition.
     */
    @Test
    public void testSetAudioRepetition() {
        mSiriusxmCommonInfo.setAudioRepetition(1);
    }

    /**
     * @brief Method to test setCurrentListUpdateEvent.
     */
    @Test
    public void testSetCurrentListUpdateEvent() {
        mSiriusxmCommonInfo.setCurrentListUpdateEvent(1);
    }

    /**
     * @brief Method to test getCurrentListUpdateEvent.
     */
    @Test
    public void testGetCurrentListUpdateEvent() {
        mSiriusxmCommonInfo.setCurrentListUpdateEvent(1);
        int result = mSiriusxmCommonInfo.getCurrentListUpdateEvent();
        Assert.assertEquals(result, 1);
    }

    /**
     * @brief Method to test setFaultEvent.
     */
    @Test
    public void testSetFaultEvent() {
        mSiriusxmCommonInfo.setFaultEvent(1);
    }

    /**
     * @brief Method to test getFaultEvent.
     */
    @Test
    public void testGetFaultEvent() {
        mSiriusxmCommonInfo.setFaultEvent(1);
        int result  = mSiriusxmCommonInfo.getFaultEvent();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test getAppStartStatus.
     */
    @Test
    public void testGetAppStartStatus() {
        mSiriusxmCommonInfo.getAppStartStatus();
    }

    /**
     * @brief Method to test setThemeModeValue.
     */
    @Test
    public void testSetThemeModeValue() {
        mSiriusxmCommonInfo.setThemeModeValue(1);
    }

    /**
     * @brief Method to test setIsNeriticTuning.
     */
    @Test
    public void testSetIsNeriticTuning() {
        mSiriusxmCommonInfo.setIsNeriticTuning(true);
    }

    /**
     * @brief Method to test getIsNeriticTuning.
     */
    @Test
    public void testGetIsNeriticTuning() {
        mSiriusxmCommonInfo.setIsNeriticTuning(true);
        boolean result = mSiriusxmCommonInfo.getIsNeriticTuning();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setPreviousAccountId.
     */
    @Test
    public void testSetPreviousAccountId() {
        mSiriusxmCommonInfo.setPreviousAccountId(1);
    }

    /**
     * @brief Method to test getPreviousAccountId.
     */
    @Test
    public void testGetPreviousAccountId() {
        mSiriusxmCommonInfo.setPreviousAccountId(1);
        int result = mSiriusxmCommonInfo.getPreviousAccountId();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test setValetMode.
     */
    @Test
    public void testSetValetMode() {
        mSiriusxmCommonInfo.setValetMode(true);
    }

    /**
     * @brief Method to test getValetMode.
     */
    @Test
    public void testGetValetMode() {
        mSiriusxmCommonInfo.setValetMode(true);
        boolean result = mSiriusxmCommonInfo.getValetMode();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setPreviousPresetInfo.
     */
    @Test
    public void testSetPreviousPresetInfo() {
        mSiriusxmCommonInfo.setPreviousPresetInfo(mPreviousPresetinfo);
    }

    /**
     * @brief Method to test getPreviousPresetInfo.
     */
    @Test
    public void testGetPreviousPresetInfo() {
        mSiriusxmCommonInfo.setPreviousPresetInfo(mPreviousPresetinfo);
        ArrayList<SiriusxmPresetInfo> result = mSiriusxmCommonInfo.getPreviousPresetInfo();
        Assert.assertEquals(mPreviousPresetinfo,result);
    }

    /**
     * @brief Method to test setAudioTimeOut.
     */
    @Test
    public void testSetAudioTimeOut() {
       mSiriusxmCommonInfo.setAudioTimeOut(true);
    }

    /**
     * @brief Method to test isAudioTimeOut.
     */
    @Test
    public void testisAudioTimeOut() {
        mSiriusxmCommonInfo.setAudioTimeOut(true);
        boolean result = mSiriusxmCommonInfo.isAudioTimeOut();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setLastChannelTuneStatus.
     */
    @Test
    public void testSetLastChannelTuneStatus() {
        mSiriusxmCommonInfo.setLastChannelTuneStatus(true);
    }

    /**
     * @brief Method to test isLastChannelTuneSuccess.
     */
    @Test
    public void testIsLastChannelTuneSuccess() {
        mSiriusxmCommonInfo.setLastChannelTuneStatus(false);
        boolean result = mSiriusxmCommonInfo.isLastChannelTuneSuccess();
        Assert.assertEquals(false,result);
    }

    /**
     * @brief Method to test setSystemState.
     */
    @Test
    public void testSetSystemState() {
        mSiriusxmCommonInfo.setSystemState(eSystemState);
    }

    /**
     * @brief Method to test getSystemState.
     */
    @Test
    public void testGetSystemState() {
        mSiriusxmCommonInfo.setSystemState(eSystemState);
        ESystemState result = mSiriusxmCommonInfo.getSystemState();
        Assert.assertEquals(eSystemState,result);
    }

    /**
     * @brief Method to test isCurrentChannelAvailable.
     */
    @Test
    public void testIsCurrentChannelAvailable() {
        mSiriusxmCommonInfo.setCurrentChannelAvailability(true);
        boolean result = mSiriusxmCommonInfo.isCurrentChannelAvailable();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setStartUpStatus.
     */
    @Test
    public void testSetStartUpStatus() {
        mSiriusxmCommonInfo.setStartUpStatus(true);
    }

    /**
     * @brief Method to test setSignalOnStartup.
     */
    @Test
    public void testSetSignalOnStartup() {
        mSiriusxmCommonInfo.setSignalOnStartup(true);
    }

    /**
     * @brief Method to test getSignalOnStartup.
     */
    @Test
    public void testgetSignalOnStartup() {
        mSiriusxmCommonInfo.setSignalOnStartup(true);
        boolean result = mSiriusxmCommonInfo.getSignalOnStartup();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setIsVehicleModelAvailable.
     */
    @Test
    public void testSetIsVehicleModelAvailable() {
        mSiriusxmCommonInfo.setIsVehicleModelAvailable(true);
    }

    /**
     * @brief Method to test getIsDeviceCallConnected
     */
    @Test
    public void test_getIsDeviceCallConnected() throws Exception {
        mSiriusxmCommonInfo.getIsDeviceCallConnected();
    }

    /**
     * @brief Method to test setIgnitionLockStatus
     */
    @Test
    public void test_setIgnitionLockStatus() throws Exception {
        mSiriusxmCommonInfo.setIgnitionLockStatus(true);
    }

    /**
     * @brief Method to test getIgnitionLockStatus
     */
    @Test
    public void test_getIgnitionLockStatus() throws Exception {
        mSiriusxmCommonInfo.getIgnitionLockStatus();
    }

    /**
     * @brief Method to test setIsDeviceCallConnected
     */
    @Test
    public void test_setIsDeviceCallConnected() throws Exception {
        mSiriusxmCommonInfo.setIsDeviceCallConnected(true);
    }

    /**
     * @brief Method to test setVehicleModelYear
     */
    @Test
    public void test_setVehicleModelYear() throws Exception {
       mSiriusxmCommonInfo.setVehicleModelYear(0);
    }

    /**
     * @brief Method to test getIsVehicleModelAvailable.
     */
    @Test
    public void testGetIsVehicleModelAvailable() {
        mSiriusxmCommonInfo.setIsVehicleModelAvailable(true);
        boolean result = mSiriusxmCommonInfo.getIsVehicleModelAvailable();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test getVehicleModelYear
     */
    @Test
    public void test_getVehicleModelYear() throws Exception {
        mSiriusxmCommonInfo.getVehicleModelYear();
        int result = mSiriusxmCommonInfo.getVehicleModelYear();
        Assert.assertEquals(0,result);

    }

    /**
     * @brief Method to test setChannelInfoForDirectTune.
     */
    @Test
    public void testSetChannelInfoForDirectTune() {
        mSiriusxmCommonInfo.setChannelInfoForDirectTune(mCurrentChannelInfo);
    }

    /**
     * @brief Method to test getChannelInfoForDirectTune.
     */
    @Test
    public void testGetChannelInfoForDirectTune() {
        mSiriusxmCommonInfo.setChannelInfoForDirectTune(mCurrentChannelInfo);
        ChannelInfo result = mSiriusxmCommonInfo.getChannelInfoForDirectTune();
        Assert.assertEquals(mCurrentChannelInfo,result);
    }

    /**
     * @brief Method to test setChannelIndexFromAllChList.
     */
    @Test
    public void testSetChannelIndexFromAllChList() {
        mSiriusxmCommonInfo.setChannelIndexFromAllChList(1);
    }

    /**
     * @brief Method to test getChannelIndexFromAllChList.
     */
    @Test
    public void testGetChannelIndexFromAllChList() {
        mSiriusxmCommonInfo.setChannelIndexFromAllChList(1);
        int result = mSiriusxmCommonInfo.getChannelIndexFromAllChList();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test setOnAppStop.
     */
    @Test
    public void setOnAppStop() {
        mSiriusxmCommonInfo.setOnAppStop(true);
    }

    /**
     * @brief Method to test setDlConnectionLostFlag.
     */
    @Test
    public void setDlConnectionLostFlag() {
        mSiriusxmCommonInfo.setDlConnectionLostFlag(true);
    }

    /**
     * @brief Method to test getDlConnectionLostFlag.
     */
    @Test
    public void testgetDlConnectionLostFlag() {
        mSiriusxmCommonInfo.setDlConnectionLostFlag(true);
        boolean result = mSiriusxmCommonInfo.getDlConnectionLostFlag();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setCurrentChannelNumber.
     */
    @Test
    public void testSetCurrentChannelNumber() {
       mSiriusxmCommonInfo.setCurrentChannelNumber(1);
    }

    /**
     * @brief Method to test getCurrentChannelNumber.
     */
    @Test
    public void getCurrentChannelNumber() {
        mSiriusxmCommonInfo.setCurrentChannelNumber(1);
        long result = mSiriusxmCommonInfo.getCurrentChannelNumber();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test setSeekUpTuning.
     */
    @Test
    public void testSetSeekUpTuning() {
        mSiriusxmCommonInfo.setSeekUpTuning(true);
    }

    /**
     * @brief Method to test isSeekUpTuning.
     */
    @Test
    public void testisSeekUpTuning() {
        mSiriusxmCommonInfo.setSeekUpTuning(true);
        boolean result = mSiriusxmCommonInfo.isSeekUpTuning();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test isTuneKnobTuning.
     */
    @Test
    public void testsetTuneKnobTuning() {
        mSiriusxmCommonInfo.setTuneKnobTuning(true);
        boolean result = mSiriusxmCommonInfo.isTuneKnobTuning();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test getAllChannelList.
     */
    @Test
    public void testGetAllChannelList() {
        mSiriusxmCommonInfo.setAllChannelList(mChannelInfoList);
        ArrayList<ChannelInfo> result = mSiriusxmCommonInfo.getAllChannelList();
        Assert.assertEquals(mChannelInfoList,result);
    }

    /**
     * @brief Method to test getThemeModeValue.
     */
    @Test
    public void testGetThemeModeValue() {
        mSiriusxmCommonInfo.setThemeModeValue(1);
        int result = mSiriusxmCommonInfo.getThemeModeValue();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test setProfileCreated.
     */
    @Test
    public void testSetProfileCreated() {
        mSiriusxmCommonInfo.setProfileCreated(true);
    }

    /**
     * @brief Method to test isProfileCreated.
     */
    @Test
    public void testIsProfileCreated() {
        mSiriusxmCommonInfo.setProfileCreated(true);
        boolean result = mSiriusxmCommonInfo.isProfileCreated();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test setPxpCategoryLogoList.
     */
    @Test
    public void testSetPxpCategoryLogoList() {
        mSiriusxmCommonInfo.setPxpCategoryLogoList(pxpCategoryLogoList);
    }

    /**
     * @brief Method to test getCallStatus.
     */
    @Test
    public void testGetCallStatus() {
        mSiriusxmCommonInfo.setCallStatus(true);
        boolean result = mSiriusxmCommonInfo.getCallStatus();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test isEnableVolumeChange.
     */
    @Test
    public void testIsEnableVolumeChange() {
        mSiriusxmCommonInfo.setEnableVolumeChange(true);
        boolean result = mSiriusxmCommonInfo.isEnableVolumeChange();
        Assert.assertEquals(true,result);
    }

    /**
     * @brief Method to test getSiriusXmPresence.
     */
    @Test
    public void testGetSiriusXmPresence() {
        mSiriusxmCommonInfo.setSiriusXmPresence(true);
        boolean result = mSiriusxmCommonInfo.getSiriusXmPresence();
        Assert.assertEquals(true,result);
    }
}

