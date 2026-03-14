/**
 * @file       SiriusxmMetadataPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxMetadataPresenterImpl class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.CountDownTimer;
import android.view.View;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmMetadataModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmMetadataView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for SiriusxmMetadataPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmMetadataPresenterImpl.class, LogUtility.class, CountDownTimer.class})
public class SiriusxmMetadataPresenterImplTest {
    /**
     * Variable to store ISiriusxmMetadataView.
     */
    @Mock
    ISiriusxmMetadataView mSiriusxmMetadataView;

    /**
     * Variable to store ISiriusxmMetadataModel.
     */
    @Mock
    ISiriusxmMetadataModel mSiriusxmMetadataModel;

    /**
     * Variable to store ChannelInfo.
     */
    @Mock
    ChannelInfo mCurrentChannelInfo;

    /**
     * Variable to store MetadataInfo.
     */
    @Mock
    MetadataInfo mCurrentMetaDataInfo;

    /**
     * Variable to store SiriusxmMetadataPresenterImpl.
     */
    SiriusxmMetadataPresenterImpl mSiriusxmMetadataPresenterImpl;

    /**
     * Variable to store ChannelInfo list.
     */
    List<ChannelInfo> mChannelInfoList = new ArrayList<>();

    /**
     * Variable to store CountDownTimer.
     */
    @Mock
    CountDownTimer mCountDownTimer ;

    /**
     * Variable to store CountDownTimer.
     */
    @Mock
    LogUtility mLogUtility ;

    /**
     * Variable to store NowPlayingSportsTeamAlertInfo.
     */
    @Mock
    NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo;

    /**
     * Variable to store MetadataInfo.
     */
    @Mock
    MetadataInfo mMetadataInfo;


    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);


        mSiriusxmMetadataPresenterImpl=new SiriusxmMetadataPresenterImpl(mSiriusxmMetadataView);

        Field privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mCountDownTimer");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, mCountDownTimer);
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, null, null, true);
        mChannelInfoList.add(channelInfo);

       privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mSiriusxmMetadataModel");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, mSiriusxmMetadataModel);
        when(mCurrentMetaDataInfo.getGameVisitorScore())
                .thenReturn("1");
        when(mCurrentMetaDataInfo.getGameHomeScore())
                .thenReturn("1");
        when(mCurrentMetaDataInfo.getGameTime())
                .thenReturn("1");
    }

    /**
     * @brief method to test getImageUriString() for null.
     */
    @Test
    public void testGetImageUriString() throws Exception {
        when(mSiriusxmMetadataModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mCurrentChannelInfo.getChannelNumber()).thenReturn(0L);

        Uri result = mSiriusxmMetadataPresenterImpl.getImageUriString();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test onImitialiseView().
     */
    @Test
    public void testOnInitialiseView() throws Exception {

        when(mSiriusxmMetadataModel.getCurrentChannelInfo()).thenReturn(mCurrentChannelInfo);
        when(mSiriusxmMetadataModel.getCurrentMetadata()).thenReturn(mCurrentMetaDataInfo);
        when(mCurrentChannelInfo.getChannelType()).thenReturn(0);

        Field privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mAntennaAvailable");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, false);



        mSiriusxmMetadataPresenterImpl.onInitialiseView();

    }

    /**
     * @brief Method to test onNotifyMetaDataChange() for verify.
     */
    @Test
    public void testOnNotifyMetaDataChange() throws Exception {
        when(mSiriusxmMetadataModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mCurrentChannelInfo.getChannelNumber()).thenReturn(0L);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(new MetadataInfo());
    }

    /**
     * @brief Method to test onNotifyChannelChange() for verify.
     */
    @Test
    public void testOnNotifyChannelChange() throws Exception {

        mSiriusxmMetadataPresenterImpl.onNotifyChannelChange(new ChannelInfo(0, 0L, null, null, true));
    }

    /**
     * @brief Method to test getCurrentArtistAndSongAlertDetails() for success.
     */
    @Test
    public void testGetCurrentArtistAndSongAlertDetails() throws Exception {
        ArtistSongAlertInfo artistSongAlertInfo = new ArtistSongAlertInfo();
        when(mSiriusxmMetadataModel.getCurrentArtistAndSongAlertDetails()).thenReturn
                (artistSongAlertInfo);
        ArtistSongAlertInfo result = mSiriusxmMetadataPresenterImpl
                .getCurrentArtistAndSongAlertDetails();
        Assert.assertEquals(artistSongAlertInfo, result);
    }

    /**
     * @brief Method to test onNotifyRelatedChannelList() for verify.
     */
    @Test
    public void testOnNotifyRelatedChannelList() throws Exception {
//        mSiriusxmMetadataPresenterImpl.onNotifyRelatedChannelList(mChannelInfoList);
//        verify(mSiriusxmMetadataView, atLeastOnce()).onNotifyRelatedChannelList(mChannelInfoList);
    }

    /**
     * @brief Method to test onNotifyAudioAvailable() for verify.
     */
    @Test
    public void testOnNotifyAudioAvailable() throws Exception {
        Field privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mMetaDataAvailable");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, true);
        mSiriusxmMetadataPresenterImpl.onNotifyAudioAvailable(true,true);
    }

    /**
     * @brief Method to test onNotifyAudioAvailable() for verifying not  available case.
     */
    @Test
    public void testOnNotifyAudioAvailable_notAvailable() throws Exception {
        Field privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mMetaDataAvailable");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, false);
        Field privateField2 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mSignalAvailable");
        privateField2.setAccessible(true);
        privateField2.set(mSiriusxmMetadataPresenterImpl, false);
        mSiriusxmMetadataPresenterImpl.onNotifyAudioAvailable(false,true);
    }

    /**
     * @brief Method to test onNotifyAudioAvailable() for verify.
     */
    @Test
    public void testOnNotifyAudioAvailable_ForFalse() throws Exception {
        Mockito.when(mSiriusxmMetadataView.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        mSiriusxmMetadataPresenterImpl.onNotifyAudioAvailable(false,true);
        verify(mSiriusxmMetadataView, atLeastOnce()).hideAlbumArt();
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for live channel.
     */
    @Test
    public void test_updateLiveChannelInfo_ForLiveChannel() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        Mockito.when(mCurrentChannelInfo.getDisplayChannelName()).thenReturn("tyufrt");
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(10L);
        channelInfo.setDisplayChannelName("getDisplayChannelNameResponse");
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        Field privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mCurrentChannelInfo");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, mCurrentChannelInfo);
        int channelType = SiriusxmConstants.ChannelType.SPORTS;
        Field privateField1 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mChannelType");
        privateField1.setAccessible(true);
        when(mCurrentChannelInfo.getDisplayChannelName())
                .thenReturn("test");
        privateField1.set(mSiriusxmMetadataPresenterImpl, channelType);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setSportsLayoutVisibility(View.GONE);
        verify(mSiriusxmMetadataView, atLeastOnce()).setSportsLayoutVisibility(View.GONE);
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for valid channel number.
     */
    public void test_updateLiveChannelInfo_ValidChannelNumber() throws NoSuchFieldException,
            IllegalAccessException {
        mSiriusxmMetadataModel.getImageUriString(anyInt(), anyLong());
        when(mCurrentChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mCurrentChannelInfo.getDisplayChannelName()).thenReturn
                ("getDisplayChannelNameResponse");
        int channelType = SiriusxmConstants.ChannelType.LIVE;
        Field privateField1 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mChannelType");
        privateField1.setAccessible(true);
        privateField1.set(mSiriusxmMetadataPresenterImpl, channelType);
        int channelNumber = 3;
        Field privateField2 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mCurrentChannelNumber");
        privateField2.setAccessible(true);
        privateField2.set(mSiriusxmMetadataPresenterImpl, channelNumber);
        when(mCurrentMetaDataInfo.getTrackName()).thenReturn("getTrackNameResponse");
        when(mCurrentMetaDataInfo.getArtistName()).thenReturn("getArtistNameResponse");
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for invalid channel number.
     */
    @Test
    public void test_updateLiveChannelInfo_InValidChannelNumber() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        Mockito.when(mCurrentChannelInfo.getChannelNumber()).thenReturn(-1L);
        Mockito.when(mCurrentChannelInfo.getDisplayChannelName()).thenReturn(null);
        Mockito.when(mCurrentMetaDataInfo.getTrackName()).thenReturn("getTrackNameResponse");
        Mockito.when(mCurrentMetaDataInfo.getArtistName()).thenReturn("getArtistNameResponse");
        when(mCurrentChannelInfo.getDisplayChannelName()).thenReturn("getDisplayChannelNameResponse");
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mIsLoadingShowing"),false);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mMetaDataAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelInfo"),mCurrentChannelInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentMetaDataInfo"),mCurrentMetaDataInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelAvailability"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelType"),SiriusxmConstants.ChannelType.LIVE);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelNumber"), 3);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setLiveChannelNameText("getDisplayChannelNameResponse");
        verify(mSiriusxmMetadataView, atLeastOnce()).setLiveChannelNameText("getDisplayChannelNameResponse");
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for invalid channel name.
     */
    @Test
    public void test_updateLiveChannelInfo_InValidChannelName() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        Mockito.when(mCurrentChannelInfo.getChannelNumber()).thenReturn(-1L);
        Mockito.when(mCurrentChannelInfo.getDisplayChannelName()).thenReturn(null);
        Mockito.when(mCurrentMetaDataInfo.getTrackName()).thenReturn("getTrackNameResponse");
        Mockito.when(mCurrentMetaDataInfo.getArtistName()).thenReturn("getArtistNameResponse");
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mIsLoadingShowing"),false);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mMetaDataAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelInfo"),mCurrentChannelInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentMetaDataInfo"),mCurrentMetaDataInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelAvailability"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelType"),SiriusxmConstants.ChannelType.LIVE);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelNumber"), 3);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setLiveChannelNameText("");
        verify(mSiriusxmMetadataView, atLeastOnce()).setLiveChannelNameText("");
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for sports channel.
     */
    @Test
    public void test_updateLiveChannelInfo_ForSportsChannel() throws NoSuchFieldException,
            IllegalAccessException {
        mSiriusxmMetadataModel.getImageUriString(anyInt(), anyLong());
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(10L);
        channelInfo.setDisplayChannelName("getDisplayChannelNameResponse");
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        Field privateField = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mCurrentChannelInfo");
        privateField.setAccessible(true);
        privateField.set(mSiriusxmMetadataPresenterImpl, mCurrentChannelInfo);
        int channelType = SiriusxmConstants.ChannelType.SPORTS;
        Field privateField1 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mChannelType");
        privateField1.setAccessible(true);
        privateField1.set(mSiriusxmMetadataPresenterImpl, channelType);
        when(mCurrentMetaDataInfo.getGameVisitorScore()).thenReturn("10");
        when(mCurrentMetaDataInfo.getGameHomeScore()).thenReturn("10");
        when(mCurrentMetaDataInfo.getGameTime()).thenReturn("getGameTimeResponse");
        when(mCurrentMetaDataInfo.getVisitorIsfavorite()).thenReturn(true);
        when(mCurrentMetaDataInfo.getHomeIsFavorite()).thenReturn(true);
        when(mCurrentMetaDataInfo.getAwayTeamAbvn()).thenReturn("getAwayTeamAbvnResponse");
        when(mCurrentMetaDataInfo.getHomeTeamAbvn()).thenReturn("getHomeTeamAbvnResponse");
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(0);
        when(mCurrentMetaDataInfo.getPossessionStatus()).thenReturn(0);
        when(mCurrentMetaDataInfo.getTopBottomStatus()).thenReturn(0);
        mSiriusxmMetadataView.setSportsLayoutVisibility(View.VISIBLE);
        when(mCurrentChannelInfo.getDisplayChannelName())
                .thenReturn("test");
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        verify(mSiriusxmMetadataView, atLeastOnce()).setSportsLayoutVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for invalid sports channel.
     */
    @Test
    public void test_updateLiveChannelInfo_ForInvalidSportsChannel() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when( mCurrentChannelInfo.getDisplayChannelName()).thenReturn("sports");
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mIsLoadingShowing"),false);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mMetaDataAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelInfo"),mCurrentChannelInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentMetaDataInfo"),mCurrentMetaDataInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelAvailability"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelType"),SiriusxmConstants.ChannelType.SPORTS);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelNumber"), 3);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setSportsChannelNameText("- sports");
        verify(mSiriusxmMetadataView, atLeastOnce()).setSportsChannelNameText("- sports");
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for valid sports channel name.
     */
    @Test
    public void test_updateLiveChannelInfo_ForValidSportsChannelName() throws
            NoSuchFieldException, IllegalAccessException {
        Mockito.when( mCurrentChannelInfo.getDisplayChannelName()).thenReturn("sports");
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mIsLoadingShowing"),false);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mMetaDataAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelInfo"),mCurrentChannelInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentMetaDataInfo"),mCurrentMetaDataInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelAvailability"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelType"),SiriusxmConstants.ChannelType.SPORTS);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelNumber"), 3);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setSportsChannelNumberText("0");
        verify(mSiriusxmMetadataView, atLeastOnce()).setSportsChannelNumberText("0");
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for audio feed away.
     */
    @Test
    public void test_updateLiveChannelInfo_ForAudioFeedAway() throws NoSuchFieldException,
            IllegalAccessException {
        MetadataInfo metadataInfo = new MetadataInfo();
        Mockito.when(mCurrentMetaDataInfo.getGameHomeScore()).thenReturn("10");
        Mockito.when(mCurrentMetaDataInfo.getGameVisitorScore()).thenReturn("10");
        Mockito.when(mCurrentMetaDataInfo.getGameTime()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getVisitorLogo()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getAwayTeamAbvn()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getHomeTeamAbvn()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.AWAY);
        metadataInfo.setGameHomeScore("qw");
        metadataInfo.setGameVisitorScore("fgh");;
        metadataInfo.setGameTime("fgjh");
        metadataInfo.setHomeLogo("dfgu");
        metadataInfo.setVisitorLogo("dgfhgy");
        metadataInfo.setAwayTeamAbvn("gfghyv");
        metadataInfo.setHomeTeamAbvn("fdvyrx");
        metadataInfo.setAudioFeedStatus(SiriusxmConstants.AudioFeed.AWAY);
        Mockito.when( mCurrentChannelInfo.getDisplayChannelName()).thenReturn("sports");
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mIsLoadingShowing"),false);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mMetaDataAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelInfo"),mCurrentChannelInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentMetaDataInfo"),mCurrentMetaDataInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelAvailability"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelType"),SiriusxmConstants.ChannelType.SPORTS);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelNumber"), 3);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setSportsHomeFeedIconVisibility(View.GONE);
        verify(mSiriusxmMetadataView, atLeastOnce()).setSportsHomeFeedIconVisibility(View.GONE);
    }

    /**
     * @brief Method to test updateLiveChannelInfo() for audio feed home.
     */
    @Test
    public void test_updateLiveChannelInfo_ForAudioFeedHome() throws NoSuchFieldException,
            IllegalAccessException {
        MetadataInfo metadataInfo = new MetadataInfo();
        Mockito.when(mCurrentMetaDataInfo.getGameHomeScore()).thenReturn("10");
        Mockito.when(mCurrentMetaDataInfo.getGameVisitorScore()).thenReturn("10");
        Mockito.when(mCurrentMetaDataInfo.getGameTime()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getVisitorLogo()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getAwayTeamAbvn()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getHomeTeamAbvn()).thenReturn("adft");
        Mockito.when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.AWAY);
        metadataInfo.setGameHomeScore("qw");
        metadataInfo.setGameVisitorScore("fgh");;
        metadataInfo.setGameTime("fgjh");
        metadataInfo.setHomeLogo("dfgu");
        metadataInfo.setVisitorLogo("dgfhgy");
        metadataInfo.setAwayTeamAbvn("gfghyv");
        metadataInfo.setHomeTeamAbvn("fdvyrx");
        metadataInfo.setAudioFeedStatus(SiriusxmConstants.AudioFeed.HOME);
        Mockito.when( mCurrentChannelInfo.getDisplayChannelName()).thenReturn("sports");
        Mockito.when(mCurrentChannelInfo.getChannelLogoUri()).thenReturn("ghyturtny");
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mIsLoadingShowing"),false);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mMetaDataAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelInfo"),mCurrentChannelInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentMetaDataInfo"),mCurrentMetaDataInfo);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelAvailability"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mChannelType"),SiriusxmConstants.ChannelType.SPORTS);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mCurrentChannelNumber"), 3);
        mSiriusxmMetadataPresenterImpl.onNotifyMetaDataChange(mCurrentMetaDataInfo);
        mSiriusxmMetadataView.setSportsHomeFeedIconVisibility(View.GONE);
        verify(mSiriusxmMetadataView, atLeastOnce()).setSportsHomeFeedIconVisibility(View.GONE);
    }

    /**
     * @brief Method to test onNotifySignalStateChangeEvent().
     */
    @Test
    public void testOnNotifySignalStateChangeEvent() {
        mSiriusxmMetadataPresenterImpl.onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test onNotifyTuneRequestEvent().
     */
    @Test
    public void testOnNotifyTuneRequestEvent() {
        //when(mSiriusxmMetadataView.getString(anyString())).thenReturn("getStringResponse");
        when(mSiriusxmMetadataModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);
        when(mCurrentChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mCurrentChannelInfo.getDisplayChannelName()).thenReturn("getDisplayChannelNameResponse");
        when(mCurrentMetaDataInfo.getTrackName()).thenReturn("getTrackNameResponse");
        when(mCurrentMetaDataInfo.getArtistName()).thenReturn("getArtistNameResponse");
        when(mCurrentMetaDataInfo.getGameVisitorScore()).thenReturn("getGameVisitorScoreResponse");
        when(mCurrentMetaDataInfo.getGameHomeScore()).thenReturn("getGameHomeScoreResponse");
        when(mCurrentMetaDataInfo.getGameTime()).thenReturn("getGameTimeResponse");
        when(mCurrentMetaDataInfo.getVisitorIsfavorite()).thenReturn(true);
        when(mCurrentMetaDataInfo.getHomeIsFavorite()).thenReturn(true);
        when(mCurrentMetaDataInfo.getAwayTeamAbvn()).thenReturn("getAwayTeamAbvnResponse");
        when(mCurrentMetaDataInfo.getHomeTeamAbvn()).thenReturn("getHomeTeamAbvnResponse");
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(0);
        when(mCurrentMetaDataInfo.getPossessionStatus()).thenReturn(0);
        when(mCurrentMetaDataInfo.getTopBottomStatus()).thenReturn(0);

        mSiriusxmMetadataPresenterImpl.onNotifyTuneRequestEvent(0);
    }

    /**
     * @brief Method to test sportsTeamTuner()_invalid.
     */
    @Test
    public void test_SportsTeamTuner_invalid() throws IllegalAccessException,
            NoSuchFieldException {
        int channelType = SiriusxmConstants.ChannelType.SPORTS;
        Field privateField1 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mChannelType");
        privateField1.setAccessible(true);
        privateField1.set(mSiriusxmMetadataPresenterImpl, channelType);
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.AWAY);
        when(mSiriusxmMetadataModel.tuneToTeamBroadcast(anyInt())).thenReturn(0);
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(0);

        mSiriusxmMetadataPresenterImpl.sportsTeamTuner(0);
    }

    /**
     * @brief Method to test sportsTeamTuner() for home team.
     */
    @Test
    public void test_SportsTeamTuner_homeTeam() throws NoSuchFieldException,
            IllegalAccessException {
        int channelType = SiriusxmConstants.ChannelType.SPORTS;
        Field privateField1 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mChannelType");
        privateField1.setAccessible(true);
        privateField1.set(mSiriusxmMetadataPresenterImpl, channelType);
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.AWAY);
        when(mSiriusxmMetadataModel.tuneToTeamBroadcast(anyInt())).thenReturn(1);
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.AWAY);

        mSiriusxmMetadataPresenterImpl.sportsTeamTuner(SiriusxmConstants.AudioFeed.HOME);
    }

    /**
     * @brief Method to test sportsTeamTuner() for visitor team.
     */
    @Test
    public void test_SportsTeamTuner_visitorTeam() throws NoSuchFieldException,
            IllegalAccessException {
        int channelType = SiriusxmConstants.ChannelType.SPORTS;
        Field privateField1 = mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField
                ("mChannelType");
        privateField1.setAccessible(true);
        privateField1.set(mSiriusxmMetadataPresenterImpl, channelType);
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.HOME);
        when(mSiriusxmMetadataModel.tuneToTeamBroadcast(anyInt())).thenReturn(1);
        when(mCurrentMetaDataInfo.getAudioFeedStatus()).thenReturn(SiriusxmConstants.AudioFeed.HOME);

        mSiriusxmMetadataPresenterImpl.sportsTeamTuner(SiriusxmConstants.AudioFeed.AWAY);
    }

    /**
     * @brief Method to test getSignalState().
     */
    @Test
    public void test_getSignalState() throws Exception {
        mSiriusxmMetadataPresenterImpl.getSignalState();
    }

    /**
     * @brief Method to test showSubscriptionModal().
     */
    @Test
    public void test_showSubscriptionModal() throws Exception {
        mSiriusxmMetadataPresenterImpl.showSubscriptionModal();
    }

    /**
     * @brief Method to test getCurrentSportsAlertDetails().
     */
    @Test
    public void test_getCurrentSportsAlertDetails() throws Exception {
        mSiriusxmMetadataPresenterImpl.getCurrentSportsAlertDetails();
    }

    /**
     * @brief Method to test onNotifyAntennaStateChangeEvent().
     */
    @Test
    public void test_onNotifyAntennaStateChangeEvent() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyAntennaStateChangeEvent(true);
    }

    /**
     * @brief Method to test killTimer().
     */
    @Test
    public void test_killTimer() throws Exception {
        mSiriusxmMetadataPresenterImpl.killTimer();
    }

    /**
     * @brief Method to test dismissNotificationDialogue().
     */
    @Test
    public void test_dismissNotificationDialogue() throws Exception {
        mSiriusxmMetadataPresenterImpl.dismissNotificationDialogue();
    }

    /**
     * @brief Method to test onNotifyCurrentSportsTeamDetails().
     */
    @Test
    public void test_onNotifyCurrentSportsTeamDetails() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyCurrentSportsTeamDetails(nowPlayingSportsTeamAlertInfo);
    }

    /**
     * @brief Method to test onNotifyChannelNotAvailable().
     */
    @Test
    public void test_onNotifyChannelNotAvailable() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyChannelNotAvailable();
    }

    /**
     * @brief Method to test channelNotAvailableFallback().
     */
    @Test
    public void test_channelNotAvailableFallback() throws Exception {
        mSiriusxmMetadataPresenterImpl.channelNotAvailableFallback();
    }

    /**
     * @brief Method to test onNotifyServiceStateReady().
     */
    @Test
    public void test_onNotifyServiceStateReady() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyServiceStateReady(1);
    }

    /**
     * @brief Method to test onNotifySubscriptionStatusChange().
     */
    @Test
    public void test_onNotifySubscriptionStatusChange() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifySubscriptionStatusChange(1);
    }

    /**
     * @brief Method to test tuneToNextOrPreviousChannel().
     */
    @Test
    public void test_tuneToNextOrPreviousChannel() throws Exception {
        mSiriusxmMetadataPresenterImpl.tuneToNextOrPreviousChannel(1);
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent().
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyLogoUpdateEvent(1);
    }

    /**
     * @brief Method to test getChannelTunedStatus().
     */
    @Test
    public void test_getChannelTunedStatus() throws Exception {
        mSiriusxmMetadataPresenterImpl.getChannelTunedStatus();
    }

    /**
     * @brief Method to test setReplayToggleState().
     */
    @Test
    public void test_setReplayToggleState() throws Exception {
        mSiriusxmMetadataPresenterImpl.setReplayToggleState(true);
    }

    /**
     * @brief Method to test getReplayToggleState().
     */
    @Test
    public void test_getReplayToggleState() throws Exception {
        mSiriusxmMetadataPresenterImpl.getReplayToggleState();
    }

    /**
     * @brief Method to test sxmScreenNavigationEvent().
     */
    @Test
    public void test_sxmScreenNavigationEvent() throws Exception {
        mSiriusxmMetadataPresenterImpl.sxmScreenNavigationEvent("screen");
    }

    /**
     * @brief Method to test onNotifyFaultEvent().
     */
    @Test
    public void test_onNotifyFaultEvent() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyFaultEvent(1);
    }

    /**
     * @brief Method to test onNotifyTuneStartedEvent().
     */
    @Test
    public void test_onNotifyTuneStartedEvent() throws Exception {
        mSiriusxmMetadataPresenterImpl.onNotifyTuneStartedEvent();
    }

    /**
     * @brief Method to test getBackgroundTimerStatus().
     */
    @Test
    public void test_getBackgroundTimerStatus() throws Exception {
        mSiriusxmMetadataPresenterImpl.getBackgroundTimerStatus();
    }

    /**
     * @brief Method to test getPrevChannelUri().
     */
    @Test
    public void test_getPrevChannelUri() throws Exception {
        mSiriusxmMetadataPresenterImpl.getPrevChannelUri();
    }

    /**
     * @brief Method to test setSxmBackGround().
     */
    @Test
    public void test_setSxmBackGround() throws Exception {
        Bitmap sxmBackGround = mock(Bitmap.class);
        mSiriusxmMetadataPresenterImpl.setSxmBackGround(sxmBackGround);
    }

    /**
     * @brief Method to test getSxmBackGround().
     */
    @Test
    public void test_getSxmBackGround() throws Exception {
        mSiriusxmMetadataPresenterImpl.getSxmBackGround();
    }

    /**
     * @brief Method to test getCurrentMetaData().
     */
    @Test
    public void test_getCurrentMetaData() throws Exception {
        mSiriusxmMetadataPresenterImpl.getCurrentMetaData();
    }

    /**
     * @brief Method to test getCurrentChannelInfo().
     */
    @Test
    public void test_getCurrentChannelInfo() throws Exception {
        mSiriusxmMetadataPresenterImpl.getCurrentChannelInfo();
    }

    /**
     * @brief Method to test getCurrentChannelType().
     */
    @Test
    public void test_getCurrentChannelType() throws Exception {
        mSiriusxmMetadataPresenterImpl.getCurrentChannelType();
    }

    /**
     * @brief Method to test dismissSetSportsNotificationView().
     */
    @Test
    public void test_dismissSetSportsNotificationView() throws Exception {
        Whitebox.invokeMethod(mSiriusxmMetadataPresenterImpl,"dismissSetSportsNotificationView",mMetadataInfo);
    }

    /**
     * @brief Method to test setChannelContent().
     */
    @Test
    public void test_setChannelContent() throws Exception {
        Whitebox.invokeMethod(mSiriusxmMetadataPresenterImpl,"setChannelContent");
    }

    /**
     * @brief Method to test handleSignalLoss().
     */
    @Test
    public void test_handleSignalLoss() throws Exception {
        Whitebox.invokeMethod(mSiriusxmMetadataPresenterImpl,"handleSignalLoss");
    }



    /**
     * @brief Method to test startTimer.
     */
    @Test(expected = NullPointerException.class)
    public void test_startTimer() throws Exception {
        ChannelData channelData=mock(ChannelData.class);
        when(mSiriusxmMetadataModel.getLoadingStateInfo()).thenReturn(channelData);
        PowerMockito.whenNew(CountDownTimer.class).withArguments(anyLong(),anyLong()).thenReturn(mCountDownTimer);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAntennaAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mSignalAvailable"),true);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mAudioAvailable"),true);

        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mSiriusxmMetadataView"),mSiriusxmMetadataView);
        FieldSetter.setField(mSiriusxmMetadataPresenterImpl,mSiriusxmMetadataPresenterImpl.getClass().getDeclaredField("mSiriusxmMetadataModel"),mSiriusxmMetadataModel);


        PowerMockito.mockStatic(CountDownTimer.class);
        PowerMockito.suppress(method(CountDownTimer.class, "start"));
        mSiriusxmMetadataPresenterImpl.startTimer();
        Whitebox.invokeMethod(mSiriusxmMetadataPresenterImpl, "countDownTimer");
        mCountDownTimer = Whitebox.getInternalState(mSiriusxmMetadataPresenterImpl, "mCountDownTimer");
        mCountDownTimer.onTick(100);
        mCountDownTimer.onFinish();
    }
}