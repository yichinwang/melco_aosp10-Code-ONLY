/**
 * @file        SiriusxmSubCategorySportsLivePresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmSubCategorySportsLivePresenterImplTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmSubCategorySportsLiveModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SiriusxmSettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmSubCategorySportsLiveView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSportsSubCategoryLiveSportsFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmSubCategorySportsLivePresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmSubCategorySportsLivePresenterImpl.class, MediaBasePresenterImpl.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmSubCategorySportsLivePresenterImplTest {

    /**
     * Variable to store object of ISiriusxmSubCategorySportsLiveModel.
     */
    @Mock
    ISiriusxmSubCategorySportsLiveModel mSiriusxmSubCategorySportsLiveModel;

    /**
     * Variable to store object of ISiriusxmSubCategoryModel.
     */
    @InjectMocks
    SiriusxmSubCategorySportsLivePresenterImpl siriusxmSubCategorySportsLivePresenterImpl;

    /**
     * Variable to store object of ISiriusxmSubCategorySportsLiveView.
     */
    @Mock
    ISiriusxmSubCategorySportsLiveView iSiriusxmSubCategorySportsLiveView;

    /**
     * Variable to store the MetaData array list.
     */
    @Mock
    private List<MetadataInfo> mLiveChannelList;

    /**
     * Variable to store the object of MetaData.
     */
    @Mock
    private MetadataInfo mMetadataInfos;

    /**
     * Variable to store the object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store object of ISiriusxmSubCategoryModel.
     */
    @Mock
    SiriusxmSportsSubCategoryLiveSportsFragment
            .SiriusxmSportsSubCategoryLiveSportsAdapter
            .SiriusxmSportsSubCategoryLiveSportsViewHolder viewHolder;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        mLiveChannelList = new ArrayList<>();
        mMetadataInfos.setIsSubscribed(true);
        mMetadataInfos.setChannelNumber(177);
        mMetadataInfos.setHomeLogo("/homeLogo");
        mMetadataInfos.setVisitorLogo("/homeLogo");
        mMetadataInfos.setGameHomeScore("10");
        mMetadataInfos.setGameVisitorScore("00");;
        mMetadataInfos.setGameTime("fgjh");
        mMetadataInfos.setHomeLogo("dfgu");
        mMetadataInfos.setVisitorLogo("dgfhgy");
        mMetadataInfos.setAwayTeamAbvn("gfghyv");
        mMetadataInfos.setHomeTeamAbvn("fdvyrx");
        mMetadataInfos.setGameState(SiriusXmConstants.SiriusxmGameState.IN_PROGRESS);
        mLiveChannelList.add(mMetadataInfos);

        MetadataInfo metadataInfos = new MetadataInfo();
        metadataInfos.setIsSubscribed(true);
        metadataInfos.setChannelNumber(323);
        metadataInfos.setHomeLogo("/homeLogo");
        metadataInfos.setVisitorLogo("/homeLogo");
        metadataInfos.setGameHomeScore("10");
        metadataInfos.setGameVisitorScore("00");;
        metadataInfos.setGameTime("fgjh");
        metadataInfos.setHomeLogo("dfgu");
        metadataInfos.setVisitorLogo("dgfhgy");
        metadataInfos.setAwayTeamAbvn("gfghyv");
        metadataInfos.setHomeTeamAbvn("fdvyrx");
        metadataInfos.setGameState(SiriusXmConstants.SiriusxmGameState.FINAL);
        mLiveChannelList.add(metadataInfos);

        MetadataInfo metadataInfo1 = new MetadataInfo();
        metadataInfo1.setIsSubscribed(true);
        metadataInfo1.setGameState("");
        metadataInfo1.setGameHomeScore("10");
        metadataInfo1.setGameVisitorScore("00");;
        metadataInfo1.setGameTime("fgjh");
        metadataInfo1.setHomeLogo("dfgu");
        metadataInfo1.setVisitorLogo("dgfhgy");
        metadataInfo1.setAwayTeamAbvn("gfghyv");
        metadataInfo1.setHomeTeamAbvn("fdvyrx");
        mLiveChannelList.add(metadataInfo1);

        MetadataInfo metadataInfo2 = new MetadataInfo();
        metadataInfo2.setIsSubscribed(false);
        metadataInfo2.setGameHomeScore("10");
        metadataInfo2.setGameVisitorScore("00");;
        metadataInfo2.setGameTime("fgjh");
        metadataInfo2.setHomeLogo("dfgu");
        metadataInfo2.setVisitorLogo("dgfhgy");
        metadataInfo2.setAwayTeamAbvn("gfghyv");
        metadataInfo2.setHomeTeamAbvn("fdvyrx");
        mLiveChannelList.add(metadataInfo2);

        ChannelInfo channelInfo = new ChannelInfo();
        when(mSiriusxmSubCategorySportsLiveModel.getCurrentChannelInfo()).thenReturn(channelInfo);
        siriusxmSubCategorySportsLivePresenterImpl.setLiveSportsList(mLiveChannelList);
    }

    /**
     * @brief Method to test constructor.
     */
    @Test
    public void test_SiriusxmSubCategorySportsLivePresenterImpl() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl = new SiriusxmSubCategorySportsLivePresenterImpl(iSiriusxmSubCategorySportsLiveView);
    }

    /**
     * @brief Method to test get current channel info.
     */
    @Test
    public void testGetCurrentChannelInfo() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo();
        when(mSiriusxmSubCategorySportsLiveModel.getCurrentChannelInfo()).thenReturn(channelInfo);

        siriusxmSubCategorySportsLivePresenterImpl.getCurrentChannelInfo();
    }

    /**
     * @brief Method to test TuneChannel.
     */
    @Test
    public void testTuneChannel() throws Exception {
        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(0);
        int result = siriusxmSubCategorySportsLivePresenterImpl.tuneChannel(0L);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getLiveSportsChannelList returns valid list .
     */
    @Test
    public void testGetLiveSportsChannelList() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test OnNotifyBrowseLiveSportsList .
     */
    @Test
    public void testOnNotifyBrowseLiveSportsList() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.onNotifyBrowseLiveSportsList(mLiveChannelList);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test notify adapter .
     */
    @Test
    public void testOnNotifyAdapter() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.onNotifyAdapter();
    }

    /**
     * @brief Method to get row count
     */
    @Test
    public void testGetRowCount() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.getRowCount();
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }


    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        siriusxmSubCategorySportsLivePresenterImpl.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        siriusxmSubCategorySportsLivePresenterImpl.playSoundEffect(9);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        siriusxmSubCategorySportsLivePresenterImpl.playAlert(9);
    }


    /**
     * @brief Method to test click event For Tune Success .
     */
    @Test
    public void testOnItemClick_ForTuneSuccess() throws Exception {

        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(1);
        siriusxmSubCategorySportsLivePresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test click event For signal state success .
     */
    @Test
    public void testOnItemClick_signal_state_success() throws Exception {

        when(mSiriusxmSubCategorySportsLiveModel.getSignalState()).thenReturn(true);
        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(1);
        siriusxmSubCategorySportsLivePresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test click event for subscribe model .
     */
    @Test
    public void testOnItemClick_subscribe_model() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.getSubscribeModal();
    }

    /**
     * @brief Method to test click event for upgrade to listen model .
     */
    @Test
    public void testOnItemClick_up_sell_model() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.getUpSellModal();
    }

    /**
     * @brief Method to test click event for getting live sports channel list .
     */
    @Test
    public void testOnItemClick_live_sports_list() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.getLiveSportChannelList();
    }

    /**
     * @brief Method to test click event for already playing .
     */
    @Test
    public void testOnItemClick_playing() throws Exception {

        when(mSiriusxmSubCategorySportsLiveModel.getSignalState()).thenReturn(true);
        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(0);
        siriusxmSubCategorySportsLivePresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test click event for Tune Failure .
     */
    @Test
    public void testOnItemClick_ForTuneFailure() throws Exception {

        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(0);
        siriusxmSubCategorySportsLivePresenterImpl.onItemClick(0);
    }

    /**
     * @brief Method to test Click event for Current Playing Channel .
     */
    @Test
    public void testOnItemClick_CurrentPlayingChannel() throws Exception {

        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(0);
        siriusxmSubCategorySportsLivePresenterImpl.onItemClick(1);
    }

    /**
     * @brief Method to test click event for unSubscribedChannel.
     */
    @Test
    public void testOnItemClick_unSubscribedChannel() throws Exception {

        when(mSiriusxmSubCategorySportsLiveModel.tuneChannel(anyLong())).thenReturn(0);
        siriusxmSubCategorySportsLivePresenterImpl.onItemClick(2);
    }

    /**
     * @brief Method to test HomeLogo ForNull .
     */
    @Test
    public void test_HomeLogo_ForNull() throws Exception {
        MetadataInfo metadataInfo = new MetadataInfo();
        siriusxmSubCategorySportsLivePresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder, 0,1);
    }

    /**
     * @brief Method to test bind repository.
     */
    @Test
    public void test_on_bind_repository() throws Exception {
        when(mSiriusxmSubCategorySportsLiveModel.getSignalState()).thenReturn(true);
        siriusxmSubCategorySportsLivePresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder, 0,1);
    }

    /**
     * @brief Method to test bind repository in-progress .
     */
    @Test
    public void test_on_bind_repository_in_progress() throws Exception {
        when(mSiriusxmSubCategorySportsLiveModel.getSignalState()).thenReturn(true);
        when(mMetadataInfos.getGameState()).thenReturn("In-progress");
        siriusxmSubCategorySportsLivePresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder, 0,1);
    }

    /**
     * @brief Method to test bind repository final .
     */
    @Test
    public void test_on_bind_repository_final() throws Exception {
        mMetadataInfos.setGameHomeScore("10");
        mMetadataInfos.setGameVisitorScore("10");;
        mMetadataInfos.setGameTime("fgjh");
        mMetadataInfos.setHomeLogo("dfgu");
        mMetadataInfos.setVisitorLogo("dgfhgy");
        mMetadataInfos.setAwayTeamAbvn("gfghyv");
        mMetadataInfos.setHomeTeamAbvn("fdvyrx");
        mMetadataInfos.setAudioFeedStatus(SiriusxmConstants.AudioFeed.AWAY);
        when(mSiriusxmSubCategorySportsLiveModel.getSignalState()).thenReturn(true);
        when(mMetadataInfos.getGameState()).thenReturn(SiriusXmConstants.SiriusxmGameState.FINAL);
        when(mMetadataInfos.getGameHomeScore()).thenReturn("10");
        when(mMetadataInfos.getGameVisitorScore()).thenReturn("10");
        List<MetadataInfo> liveChannelList =Mockito.spy(mLiveChannelList);
        when(liveChannelList.get(1)).thenReturn(mMetadataInfos);
        siriusxmSubCategorySportsLivePresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder, 1, 1);
    }

    /**
     * @brief Method to test GameState ForEmpty.
     */
    @Test
    public void test_GameState_ForEmpty() throws Exception {

        MetadataInfo mCurrentMetaDataInfo = new MetadataInfo();
        mCurrentMetaDataInfo.setGameHomeScore("10");
        mCurrentMetaDataInfo.setGameVisitorScore("00");;
        mCurrentMetaDataInfo.setGameTime("fgjh");
        mCurrentMetaDataInfo.setHomeLogo("dfgu");
        mCurrentMetaDataInfo.setVisitorLogo("dgfhgy");
        mCurrentMetaDataInfo.setAwayTeamAbvn("gfghyv");
        mCurrentMetaDataInfo.setHomeTeamAbvn("fdvyrx");
        List<MetadataInfo> liveChannelList =Mockito.spy(mLiveChannelList);
        when(liveChannelList.get(1)).thenReturn(mCurrentMetaDataInfo);
        mCurrentMetaDataInfo.setAudioFeedStatus(SiriusxmConstants.AudioFeed.AWAY);
        siriusxmSubCategorySportsLivePresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder, 1,1);
    }

    /**
     * @brief Method to test updateTuneKnobDetails.
     */
    @Test
    public void test_updateTuneKnobDetails() throws Exception {
        siriusxmSubCategorySportsLivePresenterImpl.updateTuneKnobDetails( 1,
                true);
    }

}
