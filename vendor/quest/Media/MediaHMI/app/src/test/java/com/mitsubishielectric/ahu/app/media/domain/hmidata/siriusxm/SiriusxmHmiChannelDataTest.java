/**
 * @file       SiriusxmHmiChannelDataTest.java
 * @brief      This file contains test implementation of SiriusxmHmiChannelData class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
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
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Test for SiriusxmHmiChannelDataTest class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SiriusxmHmiChannelDataTest {
    /**
     * Variable to SiriusxmHmiChannelData mock object.
     */
    @Mock
    private SiriusxmHmiChannelData mSiriusxmHmiChannelData;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        Mockito.mock(SiriusxmHmiChannelData.class);
        mSiriusxmHmiChannelData = new SiriusxmHmiChannelData();
    }

    @Test
    public void test_SiriusxmHmiChannelData() {
        mSiriusxmHmiChannelData = new SiriusxmHmiChannelData(mParcel);
    }

    @Test
    public void test_getChannelLogo() {
        String logoUri = "data/image/logo.png";
        mSiriusxmHmiChannelData.setChannelLogo(logoUri);
        Assert.assertEquals(logoUri, mSiriusxmHmiChannelData.getChannelLogo());
    }

    @Test
    public void test_setChannelLogo() {
        String logoUri = "data/image/logo.png";
        mSiriusxmHmiChannelData.setChannelLogo(logoUri);
        Assert.assertEquals(logoUri, mSiriusxmHmiChannelData.getChannelLogo());
    }

    @Test
    public void getWsId() {
        mSiriusxmHmiChannelData.setWsId(10);
        Assert.assertEquals(10, mSiriusxmHmiChannelData.getWsId());
    }

    @Test
    public void test_getHomeTeamLogo() {
        String logoUri = "data/image/logo.png";
        mSiriusxmHmiChannelData.setHomeTeamLogo(logoUri);
        Assert.assertEquals(logoUri, mSiriusxmHmiChannelData.getHomeTeamLogo());
    }

    @Test
    public void test_getAwayTeamLogo() {
        String logoUri = "data/image/logo_away.png";
        mSiriusxmHmiChannelData.setAwayTeamLogo(logoUri);
        Assert.assertEquals(logoUri, mSiriusxmHmiChannelData.getAwayTeamLogo());
    }

    @Test
    public void test_getContentType() {
        mSiriusxmHmiChannelData.setContentType(SiriusxmConstants.ChannelType.SPORTS);
        Assert.assertEquals(SiriusxmConstants.ChannelType.SPORTS, mSiriusxmHmiChannelData.getContentType());
    }

    @Test
    public void test_getChannelName() {
        String channelName = "Sports Channel";
        mSiriusxmHmiChannelData.setChannelName(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getChannelName());
    }


    @Test
    public void test_getAwayTeamNickName() {
        String channelName = "Sports away";
        mSiriusxmHmiChannelData.setAwayTeamNickName(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getAwayTeamNickName());
    }


    @Test
    public void test_getHomeTeamNickName() {
        String channelName = "Sports Home";
        mSiriusxmHmiChannelData.setHomeTeamNickName(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getHomeTeamNickName());
    }

    @Test
    public void test_getHomeTeamName() {
        String channelName = "Sports Home";
        mSiriusxmHmiChannelData.setHomeTeamName(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getHomeTeamName());
    }

    @Test
    public void test_getAwayTeamName() {
        String channelName = "Sports away";
        mSiriusxmHmiChannelData.setAwayTeamName(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getAwayTeamName());
    }

    @Test
    public void test_getAwayTeamAbvn() {
        String channelName = "Sports Abvn";
        mSiriusxmHmiChannelData.setAwayTeamAbvn(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getAwayTeamAbvn());
    }

    @Test
    public void test_getHomeTeamAbvn() {
        String channelName = "Home Abvn";
        mSiriusxmHmiChannelData.setHomeTeamAbvn(channelName);
        Assert.assertEquals(channelName, mSiriusxmHmiChannelData.getHomeTeamAbvn());
    }

    @Test
    public void test_getArtist() {
        String artist = "Artist";
        mSiriusxmHmiChannelData.setArtist(artist);
        Assert.assertEquals(artist, mSiriusxmHmiChannelData.getArtist());
    }

    @Test
    public void test_getChannelDescription() {
        String description = "Sample description";
        mSiriusxmHmiChannelData.setChannelDescription(description);
        Assert.assertEquals(description, mSiriusxmHmiChannelData.getChannelDescription());
    }

    @Test
    public void test_getScore() {
        String score = "10";
        mSiriusxmHmiChannelData.setScore(score);
        Assert.assertEquals(score, mSiriusxmHmiChannelData.getScore());
    }

    @Test
    public void test_getChannelAvailability() {
        mSiriusxmHmiChannelData.setChannelAvailability(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getChannelAvailability());
    }

    @Test
    public void test_getSelectedCategory() {
        mSiriusxmHmiChannelData.setSelectedCategory(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getSelectedCategory());
    }

    @Test
    public void test_getChannelNum() {
        mSiriusxmHmiChannelData.setChannelNum(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getChannelNum());
    }

    @Test
    public void test_getAwayTeamId() {
        mSiriusxmHmiChannelData.setAwayTeamId(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getAwayTeamId());
    }

    @Test
    public void test_getAwayTeamLeague() {
        mSiriusxmHmiChannelData.setAwayTeamLeague(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getAwayTeamLeague());
    }

    @Test
    public void test_getHomeTeamId() {
        mSiriusxmHmiChannelData.setHomeTeamId(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getHomeTeamId());
    }

    @Test
    public void test_getHomeTeamLeague() {
        mSiriusxmHmiChannelData.setHomeTeamLeague(MediaConstants.CONST_ZERO);
        Assert.assertEquals(MediaConstants.CONST_ZERO, mSiriusxmHmiChannelData.getHomeTeamLeague());
    }

    @Test
    public void test_getAwayTeamKey() {
        String description = "Away tem key";
        mSiriusxmHmiChannelData.setAwayTeamKey(description);
        Assert.assertEquals(description, mSiriusxmHmiChannelData.getAwayTeamKey());
    }

    @Test
    public void test_getHomeTeamKey() {
        String description = "Home team key";
        mSiriusxmHmiChannelData.setHomeTeamKey(description);
        Assert.assertEquals(description, mSiriusxmHmiChannelData.getHomeTeamKey());
    }

    @Test
    public void test_getMature() {
        mSiriusxmHmiChannelData.getMature();
    }

    @Test
    public void test_setMature() {
        mSiriusxmHmiChannelData.setMature(true);
    }

    @Test
    public void test_writeToParcel() {
        mSiriusxmHmiChannelData.writeToParcel(mParcel,1);
    }

    @Test
    public void test_describeContents() {
        mSiriusxmHmiChannelData.describeContents();
    }

}
