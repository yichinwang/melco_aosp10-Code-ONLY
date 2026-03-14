/*
 * @file      SiriusxmObjectConverterTest.java
 * @brief     SiriusXM objects converter testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;
import android.util.PrintWriterPrinter;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsLogoResponse;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.siriusxm.audio.player.adts.C;
import com.siriusxm.emma.generated.Album;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.ImageType;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.NowPlayingBaseInformation;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.ScalarSportsEventState;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.SportsAiringBias;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSportsAiring;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorUnsignedChar;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        SiriusxmServiceManager.class,
        ServiceManager.class,
        SiriusxmObjectConverter.class,
        LogUtility.class,
        ChannelInfo.class,
        ServiceUtil.class,
        SportsAiringBias.class})
@PowerMockListener(AnnotationEnabler.class)

/**
 * @brief Junit Test class for SiriusxmObjectConverter.
 */
public class SiriusxmObjectConverterTest {

    /**
     * Member variable for keeping the SiriusxmObjectConverter instance.
     */
    @InjectMocks
    SiriusxmObjectConverter mSiriusxmObjectConverter;

    /**
     * Member variable for keeping the value for LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the ServiceManager instance.
     */
    @Mock
    private ServiceManager siriusxmServiceManager;

    /**
     * Member variable for keeping the ServiceManager instance.
     */
    @Mock
    private ServiceManager serviceManager;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance.
     */
    @Mock
    private SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the ChannelInfo instance.
     */
    @Mock
    private ChannelInfo mChannelInfo;

    /**
     * Member variable for keeping the LiveChannel instance.
     */
    @Mock
    LiveChannel mLiveChannel;

    /**
     * Member variable for keeping the NowPlayingLiveChannelInformation instance.
     */
    @Mock
    private NowPlayingLiveChannelInformation mInfo;

    @Mock
    ServiceManager mServiceManager;

    @Mock
    SportsEvent sportsEvent;

    /**
     * Variable to store the value of VectorLiveChannel
     */
    @Mock
    VectorLiveChannel mVectorLiveChannel;

    /**
     * Variable to store the value of MetadataInfo
     */
    @Mock
    MetadataInfo mMetadataInfo;

    /**
     * Variable to store the value of Cut
     */
    @Mock
    Cut mCut;

    /**
     * Variable to store the value of ChannelInfo
     */
    @Mock
    ChannelInfo currentChannelInfo;

    /**
     * Variable to store the value of Counter
     */
    @Mock
    Counter mCounter;

    /**
     * Variable to store the value of NowPlayingLiveChannelInformation
     */
    @Mock
    NowPlayingLiveChannelInformation info;


    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceManager.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.mockStatic(SiriusxmObjectConverter.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(ChannelInfo.class);
        PowerMockito.mockStatic(SportsAiringBias.class);
        mChannelInfo = new ChannelInfo();
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        when(SiriusxmObjectConverter.getInstance()).thenReturn(mSiriusxmObjectConverter);
    }

    /**
     * @brief Method to test handleMessage.
     */
    @Test
    public void testGetInstance() throws Exception {
        SiriusxmObjectConverter result = SiriusxmObjectConverter.getInstance();
        Assert.assertEquals(mSiriusxmObjectConverter, result);
    }

    /**
     * @brief Method to test convertToChannelInfo.
     */
    @Test
    public void testconvertToChannelInfo() {
        when(FwImages.getChannelLogoUri(mLiveChannel.channelNumber())).thenReturn(mock(Uri.class));
        File newFile = mock(File.class);
        when(SiriusxmObjectConverter.getUriFromFile(newFile)).thenReturn(mock(Uri.class));
        when(SiriusxmObjectConverter.getUriFromFile(newFile).toString()).thenReturn("");
        mSiriusxmObjectConverter.convertToChannelInfo(mLiveChannel,mInfo,0);
    }

    /**
     * @brief Method to test convertToSportsChannelInfo.
     */
    @Test
    public void testConvertToSportsChannelInfo() {
        LiveChannel channel = mock(LiveChannel.class);
        NowPlayingSportsChannelInformation info = mock(NowPlayingSportsChannelInformation.class);
        SportsEvent event = mock(SportsEvent.class);
        ScalarSportsEventState eventState = mock(ScalarSportsEventState.class);
        when(event.state()).thenReturn(eventState);
        TestUtils.setFieldValue("mChannelInfo",mSiriusxmObjectConverter,mChannelInfo);
        when(FwImages.getChannelLogoUri(mLiveChannel.channelNumber())).thenReturn(mock(Uri.class));
        mSiriusxmObjectConverter.convertToSportsChannelInfo(info, event,
                channel, 0);
    }
    /**
     * @brief Method to test convertToBitmap.
     */
    @Test
    public void testConvertToBitmap() {
//        Bitmap result = SiriusxmObjectConverter.convertToBitmap(mock(VectorUnsignedChar.class));
//        Assert.assertEquals(null, result);
        VectorUnsignedChar imageData = mock(VectorUnsignedChar.class);
        mSiriusxmObjectConverter.convertToBitmap(imageData);
    }

    /**
     * Method to test setArtistAndTrack
     */
    @Test
    public void test_setArtistAndTrack() throws Exception {
        when(mCut.getAlbum(any())).thenReturn(Status.OK);
        when(mCut.getArtists(any())).thenReturn(Status.OK);
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setArtistAndTrack", mCut, mMetadataInfo);
    }


    /**
     * Method to test getSuperCategoryInfo
     */
    @Test
    public void test_getSuperCategoryInfo() {
        SuperCategory superCategory = mock(SuperCategory.class);
        mSiriusxmObjectConverter.getSuperCategoryInfo(superCategory);
    }

    /**
     * Method to test getCategoryInfo
     */
    @Test
    public void test_getCategoryInfo() {
        Category category = mock(Category.class);
        mSiriusxmObjectConverter.getCategoryInfo(category);
    }

    /**
     * Method to test saveImage
     */
    @Test
    public void test_saveImage() {
        Bitmap bitmap = mock(Bitmap.class);
        mSiriusxmObjectConverter.saveImage(bitmap,"fileName","directoryPath");
    }

    /**
     * Method to test setTopBottomStatus
     */
    @Test
    public void test_setTopBottomStatus() throws Exception {
        when(sportsEvent.currentDivision()).thenReturn("T");
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setTopBottomStatus",sportsEvent,mMetadataInfo );
        when(sportsEvent.currentDivision()).thenReturn("M");
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setTopBottomStatus",sportsEvent,mMetadataInfo );
        when(sportsEvent.currentDivision()).thenReturn("B");
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setTopBottomStatus",sportsEvent,mMetadataInfo );
        when(sportsEvent.currentDivision()).thenReturn("E");
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setTopBottomStatus",sportsEvent,mMetadataInfo );
        when(sportsEvent.currentDivision()).thenReturn("F");
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setTopBottomStatus",sportsEvent,mMetadataInfo );
        when(sportsEvent.currentDivision()).thenReturn("G");
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setTopBottomStatus",sportsEvent,mMetadataInfo );
    }

    /**
     * Method to test setAudioFeedStatus
     */
    @Test
    public void test_setAudioFeedStatus() throws Exception {
        when(sportsEvent.getAirings(any())).thenReturn(Status.OK);
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setAudioFeedStatus", sportsEvent,mMetadataInfo,0L);
    }

    /**
     * Method to test setMetadataAudioFeedStatus
     */
    @Test
    public void test_setMetadataAudioFeedStatus() throws Exception {
        SportsAiringBias bias =mock(SportsAiringBias.class);
        when(mMetadataInfo.getGameState()).thenReturn(anyString());
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "setMetadataAudioFeedStatus", mLiveChannel,0L,bias,mMetadataInfo);
    }

    /**
     * @brief Method to test clearCachedBrowseImages.
     */
    @Test
    public void testClearCachedBrowseImages() {
        when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        when(SiriusxmServiceManager.getInstance()
                .getContext()).thenReturn(mock(Context.class));
        when(SiriusxmServiceManager.getInstance()
                .getContext().getFilesDir()).thenReturn(mock(File.class));
        mSiriusxmObjectConverter.clearCachedBrowseImages();
    }

    /**
     * Method to test checkAndNotifySportsMetaData
     */
    @Test
    public void test_checkAndNotifySportsMetaData() throws Exception {
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "checkAndNotifySportsMetaData", mMetadataInfo);
    }

//    /**
//     * Method to test handleAsyncVisitorTeamData
//     */
//    @Test
//    public void test_handleAsyncVisitorTeamData() throws Exception {
//        Whitebox.invokeMethod(mSiriusxmObjectConverter, "handleAsyncVisitorTeamData", sportsEvent,mMetadataInfo,0L,asyncResult);
//    }

    /**
     * @brief Method to test getContextualBanner.
     */
    @Test
    public void testgetContextualBanner() throws Exception {
        LiveChannel liveChannel = mock(LiveChannel.class);
        Whitebox.invokeMethod(mSiriusxmObjectConverter,"getContextualBanner",liveChannel);
    }

    /**
     * @brief Method to test saveImageAndGetUri.
     */
    @Test
    public void testSaveImageAndGetUri() {
        VectorUnsignedChar imageData = mock(VectorUnsignedChar.class);
        when(SiriusxmServiceManager.getInstance().getContext()).thenReturn(mock(Context.class));
        when(SiriusxmObjectConverter.getUriFromFile(any(),any())).thenReturn(mock(Uri.class));
        mSiriusxmObjectConverter.saveImageAndGetUri(imageData,"imageName","directoryName");
    }

    /**
     * Method to test getBannerForSportsEvent
     */
    @Test
    public void test_getBannerForSportsEvent() {
        mSiriusxmObjectConverter.getBannerForSportsEvent(sportsEvent);
    }

    /**
     * Method to test getAlbumFromLiveChannel
     */
    @Test
    public void test_getAlbumFromLiveChannel() {
        mSiriusxmObjectConverter.getAlbumFromLiveChannel(mLiveChannel);
    }

    /**
     * @brief Method to test getArtistFromLiveChannel.
     */
    @Test
    public void testgetArtistFromLiveChannel() {
//        LiveChannel liveChannel= mock(LiveChannel.class);
        mSiriusxmObjectConverter.getArtistFromLiveChannel(mLiveChannel);
    }

    /**
     * Method to test getUriFromFile
     */
    @Test
    public void test_getUriFromFile2() {
        mSiriusxmObjectConverter.getUriFromFile("filename","directory");
    }

    /**
     * Method to test getArtistFromLiveChannel
     */
    @Test
    public void test_getArtistFromLiveChannel() throws Exception {
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getArtistFromLiveChannel", mLiveChannel);
    }

    /**
     * Method to test getGameStartTime
     */
    @Test
    public void test_getGameStartTime() throws Exception {
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getGameStartTime", sportsEvent);
    }

    /**
     * Method to test getUpsellStatus
     */
    @Test
    public void test_getUpsellStatus() throws Exception {
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getUpsellStatus", mLiveChannel);
    }

    /**
     * Method to test getUriFromFile
     */
    @Test
    public void test_getUriFromFile() {
        mSiriusxmObjectConverter.getUriFromFile("fileName");
    }


    /**
     * @brief Method to test convertCharShortToByte.
     */
    @Test
    public void testConvertCharShortToByte() {
        Class[] classes = new Class[1];
        classes[0] = short.class;
        Object[] params = new Object[1];
        params[0] = (short) 1;
        TestUtils.getMethod("convertCharShortToByte", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test saveImage.
     */
    @Test
    public void testSaveImage1() {
        Class[] classes = new Class[2];
        classes[0] = Bitmap.class;
        classes[1] = String.class;
        Object[] params = new Object[2];
        params[0] = null;
        params[1] = null;
        TestUtils.getMethod("saveImage", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test saveImage.
     */
    @Test
    public void testSaveImage() {
        Class[] classes = new Class[3];
        classes[0] = Bitmap.class;
        classes[1] = String.class;
        classes[2] = String.class;
        Object[] params = new Object[3];
        params[0] = null;
        params[1] = null;
        params[2] = null;
        TestUtils.getMethod("saveImage", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test handleAsyncHomeTeamData.
     */
    @Test
    public void testHandleAsyncHomeTeamData() throws Exception {
//        Class[] classes = new Class[1];
//        classes[0] = SportsEvent.class;
//        Object[] params = new Object[1];
//        params[0] = null;
//        TestUtils.getMethod("handleAsyncHomeTeamData", mSiriusxmObjectConverter, classes, params);
        AsyncResult<Boolean> asyncResult = mock(AsyncResult.class);
        Whitebox.invokeMethod(mSiriusxmObjectConverter,"handleAsyncHomeTeamData",sportsEvent,mMetadataInfo,0L,asyncResult);
    }

    /**
     * @brief Method to test handleAsyncVisitorTeamData.
     */
    @Test
    public void testHandleAsyncVisitorTeamData() {
        Class[] classes = new Class[1];
        classes[0] = SportsEvent.class;
        Object[] params = new Object[1];
        params[0] = null;
        TestUtils.getMethod("handleAsyncVisitorTeamData", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test handleImageFromImageSet.
     */
    @Test
    public void testHandleImageFromImageSet1() {
        Class[] classes = new Class[4];
        classes[0] = ImageSet.class;
        classes[1] = ImageSelector.class;
        classes[2] = SiriusxmObjectConverter.ImageType.class;
        classes[3] = String.class;
        Object[] params = new Object[4];
        params[0] = null;
        params[1] = null;
        params[2] = null;
        params[3] = "";
        TestUtils.getMethod("handleImageFromImageSet", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test handleImageFromImageSet.
     */
    @Test
    public void testHandleImageFromImageSet() {
        Class[] classes = new Class[5];
        classes[0] = ImageSet.class;
        classes[1] = ImageSelector.class;
        classes[2] = SiriusxmObjectConverter.ImageType.class;
        classes[3] = String.class;
        classes[4] = int.class;
        Object[] params = new Object[5];
        params[0] = null;
        params[1] = null;
        params[2] = null;
        params[3] = "";
        params[4] = 1;
        TestUtils.getMethod("handleImageFromImageSet", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test notifyPath.
     */
    @Test
    public void testNotifyPath1() {
        Class[] classes = new Class[1];
        classes[0] = SiriusxmObjectConverter.ImageType.class;
        Object[] params = new Object[1];
        params[0] = null;
        TestUtils.getMethod("notifyPath", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test notifyPath.
     */
    @Test
    public void testNotifyPath_channel_logo() {
        Class[] classes = new Class[1];
        classes[0] = SiriusxmObjectConverter.ImageType.class;
        SiriusxmObjectConverter.ImageType imageType = SiriusxmObjectConverter.ImageType.CHANNEL_LOGO;
        Object[] params = new Object[1];
        params[0] = imageType;
        TestUtils.getMethod("notifyPath", mSiriusxmObjectConverter, classes, params);


    }

    /**
     * @brief Method to test notifyPath.
     */
    @Test
    public void testNotifyPath() {
        Class[] classes = new Class[3];
        classes[0] = String.class;
        classes[1] = ImageType.class;
        classes[2] = int.class;
        Object[] params = new Object[3];
        params[0] = "";
        params[1] = null;
        params[2] = 1;
        TestUtils.getMethod("notifyPath", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test getChannelIndex.
     */
    @Test
    public void testGetChannelIndex() {
        mSiriusxmObjectConverter.getChannelIndex(1,true);
    }

    /**
     * Method to test getForYouChannelTileInfo
     */
    @Test
    public void test_getForYouChannelTileInfo() {
        LiveChannel liveChannel = mock(LiveChannel.class);
        when(FwImages.getChannelLogoUri(liveChannel.channelNumber())).thenReturn(mock(Uri.class));
        mSiriusxmObjectConverter.getForYouChannelTileInfo(liveChannel);
    }

    /**
     * Method to test getBannerForLiveChannel
     */
    @Test
    public void test_getBannerForLiveChannel() throws Exception {
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getBannerForLiveChannel", mLiveChannel);
    }

    /**
     * @brief Method to test getSportsEventState.
     */
    @Test
    public void testgetSportsEventState() {
        mSiriusxmObjectConverter.getSportsEventState("Abandoned");
    }

    /**
     * @brief Method to test getFavoritesObject.
     */
    @Test
    public void testgetFavoritesObject() {
        mSiriusxmObjectConverter.getFavoritesObject();
    }
    /**
     * @brief Method to test convertAudioStatus.
     */
    @Test
    public void testconvertAudioStatus() {
        mSiriusxmObjectConverter.convertAudioStatus(true);
        mSiriusxmObjectConverter.convertAudioStatus(false);
    }

    /**
     * Method to test notifyChannelInfo
     */
    @Test
    public void test_notifyChannelInfo() throws Exception {
        when(SiriusxmCommonInfo.getInstance().getFencingToken()).thenReturn(0L);
//        when(mCounter.isLimitReached()).thenReturn(true);
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "notifyChannelInfo", 0L,mChannelInfo,currentChannelInfo,mCounter);
    }

    /**
     * Method to test getImageSetForAlbum
     */
    @Test
    public void test_getImageSetForAlbum() throws Exception {
        when(info.getCut(any())).thenReturn(Status.OK);
        when(mCut.getAlbum(any())).thenReturn(Status.OK);
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getImageSetForAlbum", info, mMetadataInfo);
        when(info.getCut(any())).thenReturn(Status.Error);
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getImageSetForAlbum", info, mMetadataInfo);
    }

    /**
     * @brief Method to test handleAlbumArt.
     */
    @Test
    public void testHandleAlbumArt() {
        Class[] classes = new Class[1];
        classes[0] = Album.class;
        Album album = null;
        Object[] params = new Object[1];
        params[0] = album;
        TestUtils.getMethod("handleAlbumArt", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test clearDirectory.
     */
    @Test
    public void testClearDirectory() {
        Class[] classes = new Class[1];
        classes[0] = String.class;
        Object[] params = new Object[1];
        params[0] = "";
        TestUtils.getMethod("clearDirectory", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test getVisitorTeamObject.
     */
    @Test
    public void testGetVisitorTeamObject() {
        Class[] classes = new Class[4];
        classes[0] = SportsLogoResponse.class;
        classes[1] = ImageSelector.class;
        classes[2] = int.class;
        classes[3] = int.class;
        Object[] params = new Object[4];
        params[0] = null;
        params[1] = null;
        params[2] = 1;
        params[3] = 1;
        TestUtils.getMethod("getVisitorTeamObject", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test getVisitorImageDatObject.
     */
    @Test
    public void testGetVisitorImageDatObject() {
        Class[] classes = new Class[4];
        classes[0] = SportsLogoResponse.class;
        classes[1] = String.class;
        classes[2] = int.class;
        classes[3] = int.class;
        Object[] params = new Object[4];
        params[0] = null;
        params[1] = null;
        params[2] = 1;
        params[3] = 1;
        TestUtils.getMethod("getVisitorImageDatObject", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test getHomeTeamObject.
     */
    @Test
    public void testGetHomeTeamObject() {
        Class[] classes = new Class[4];
        classes[0] = SportsLogoResponse.class;
        classes[1] = ImageSelector.class;
        classes[2] = int.class;
        classes[3] = int.class;
        Object[] params = new Object[4];
        params[0] = null;
        params[1] = null;
        params[2] = 1;
        params[3] = 1;
        TestUtils.getMethod("getHomeTeamObject", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test getHomeImageDatObject.
     */
    @Test
    public void testGetHomeImageDatObject() {
        Class[] classes = new Class[4];
        classes[0] = SportsLogoResponse.class;
        classes[1] = String.class;
        classes[2] = int.class;
        classes[3] = int.class;
        Object[] params = new Object[4];
        params[0] = null;
        params[1] = null;
        params[2] = 1;
        params[3] = 1;
        TestUtils.getMethod("getHomeImageDatObject", mSiriusxmObjectConverter, classes, params);
    }

    /**
     * @brief Method to test getLiveSportsChannelList.
     */
    @Test
    public void testGetLiveSportsChannelList() throws Exception {
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getSportsService(any())).thenReturn(mock(ISportsService.class));
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(mSiriusxmServiceManager.getServiceManager()).thenReturn(siriusxmServiceManager);
        mSiriusxmObjectConverter.getLiveSportsChannelList();
    }

    /**
     * Method to test processSportsEvent
     */
    @Test
    public void test_processSportsEvent() throws Exception {
        VectorSportsEvent vectorSportsEvent = mock(VectorSportsEvent.class);
        when(SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "processSportsEvent", vectorSportsEvent);
        when(vectorSportsEvent.isNull()).thenReturn(true);
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "processSportsEvent", vectorSportsEvent);
    }

    /**
     * @brief Method to test getLiveSportsChannelList when service manager is null.
     */
    @Test
    public void testGetLiveSportsChannelList_Null() throws Exception {
        when( SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        when(SiriusxmServiceManager.getInstance().getServiceManager()).thenReturn(null);
        mSiriusxmObjectConverter.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test getForYouSportsTileInfo
     */
    @Test
    public void testGetForYouSportsTileInfo() throws Exception {
        when(SiriusxmServiceManager.getInstance().getServiceManager()).thenReturn(null);
        when(sportsEvent.state()).thenReturn(mock(ScalarSportsEventState.class));
        when(sportsEvent.getChannel(any())).thenReturn(mock(Status.class));
        when(sportsEvent.getChannel(any())).thenReturn(Status.OK);
        LiveChannel sportsLiveChannel = mock(LiveChannel.class);
        when(FwImages.getChannelLogoUri(sportsLiveChannel.channelNumber())).thenReturn(mock(Uri.class));
        mSiriusxmObjectConverter.getForYouSportsTileInfo(sportsEvent);
        when(sportsEvent.getChannel(any())).thenReturn(Status.Error);
        mSiriusxmObjectConverter.getForYouSportsTileInfo(sportsEvent);
    }

    /**
     * @brief Method to test getSubscriptionStatus
     */
    @Test
    public void testGetSubscriptionStatus() throws Exception {
        SATSubscriptionStatus satSubscriptionStatus = mock(SATSubscriptionStatus.class);
        mSiriusxmObjectConverter.getSubscriptionStatus(satSubscriptionStatus);
        mSiriusxmObjectConverter.getSubscriptionStatus(null);
    }

    /**
     * @brief Method to test getChannelSiriusxmPresetInfo
     */
    @Test
    public void testgetChannelSiriusxmPresetInfo() {
        StringType key = mock(StringType.class);
        mSiriusxmObjectConverter.getChannelSiriusxmPresetInfo(key,mLiveChannel);
    }

    /**
     * @brief Method to test replaceString
     */
    @Test
    public void testReplaceString() {
        String result = mSiriusxmObjectConverter.replaceString("categoryName");
//        Assert.assertEquals(mSiriusxmObjectConverter, result);
    }

    /**
     * @brief Method to test getMetaData
     */
    @Test
    public void testGetMetaData() {
        mSiriusxmObjectConverter.getMetaData(mLiveChannel);
    }

    /**
     * @brief Method to test updatePlayHeadControls
     */
    @Test
    public void testUpdatePlayHeadControls() {
        NowPlayingBaseInformation baseInformation = mock(NowPlayingBaseInformation.class);
        when( SiriusxmServiceManager.getInstance().getSiriusxmNotifications()).thenReturn(mock(SiriusxmNotifications.class));
        mSiriusxmObjectConverter.updatePlayHeadControls(baseInformation);
    }

    /**
     * @brief Method to test getChannelAvailabilityUpsellStatus
     */
    @Test
    public void testGetChannelAvailabilityUpsellStatus() {
        SiriusxmChannelContent siriusxmChannelContent = mock(SiriusxmChannelContent.class);
        mSiriusxmObjectConverter.getChannelAvailabilityUpsellStatus(mLiveChannel,siriusxmChannelContent);
    }

    /**
     * @brief Method to test getChannelAvailabilityStatus
     */
    @Test
    public void testgetChannelAvailabilityStatus() {
        mSiriusxmObjectConverter.getChannelAvailabilityStatus(mLiveChannel);
    }

    /**
     * Method to test isFileExist
     */
    @Test
    public void test_isFileExist() {
        Uri uri = mock(Uri.class);
        mSiriusxmObjectConverter.isFileExist(uri);
    }

    /**
     * Method to test getChannelInfo
     */
    @Test
    public void test_getChannelInfo() {
        when(FwImages.getChannelLogoUri(mLiveChannel.channelNumber())).thenReturn(mock(Uri.class));
        mSiriusxmObjectConverter.getChannelInfo(mLiveChannel);
        when(mLiveChannel.channelNumber()).thenReturn(1L);
        mSiriusxmObjectConverter.getChannelInfo(mLiveChannel);
    }

    /**
     * Method to test getContextualBanner
     */
    @Test
    public void test_getContextualBanner() throws Exception {
        Whitebox.invokeMethod(mSiriusxmObjectConverter, "getContextualBanner", mLiveChannel);
    }
}

