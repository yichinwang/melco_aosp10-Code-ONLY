/**
 * @file        SiriusxmForYouPresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmForYouPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmForYouModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmForYouView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmForYouPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmForYouPresenterImpl.class,ISiriusxmForYouModel.class,ISiriusxmForYouView.class})
public class SiriusxmForYouPresenterImplTest {

    /**
     * Variable to store object of ISiriusxmForYouModel.
     */
    @Mock
    ISiriusxmForYouModel mSiriusxmForYouModel;

    /**
     * Variable to store object of ISiriusxmForYouView.
     */
    @Mock
    ISiriusxmForYouView mSiriusxmForYouView;


    /**
     * Variable to store the mock object of ui update handler.
     */
    @Mock
    private  Handler mUiHandler;

    /**
     * Variable to store object of for you arrayList.
     */
    private ArrayList<ForYouInfo>forYouInfos;

    /**
     * Variable to store object of SiriusxmSubCategoryPresenterImpl.
     */
    @InjectMocks
    SiriusxmForYouPresenterImpl siriusxmForYouPresenterImpl;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        try {
            setPrivateField(mUiHandler,"mUiHandler");
        } catch (Exception e) {
            e.printStackTrace();
        }
        forYouInfos = new ArrayList<>();
        ForYouInfo channelInfo = new ForYouInfo();
        channelInfo.setIsSubscribed(true);
        channelInfo.setForYouTileType("channel");
        channelInfo.setChannelNumber(20);
        channelInfo.setChannelCategory("pop");
        forYouInfos.add(channelInfo);

        ForYouInfo channelInfo1 = new ForYouInfo();
        channelInfo1.setIsSubscribed(true);
        channelInfo1.setForYouTileType("sports");
        channelInfo1.setChannelNumber(2);
        channelInfo.setChannelCategory("sports");
        channelInfo1.setIsFreeToAir(true);
        forYouInfos.add(channelInfo1);

    }

    /**
     * @brief Method to test constructor.
     */
    @Test
    public void test_SiriusxmForYouPresenterImpl() throws Exception {
        siriusxmForYouPresenterImpl = new SiriusxmForYouPresenterImpl(mSiriusxmForYouView);
    }

    /**
     * @brief Method to test get GetCurrentChannelInfo returns valid list .
     */
    @Test
    public void testGetCurrentChannelInfo() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo(0, 0L, null, null, true);
        when(mSiriusxmForYouModel.getCurrentChannelInfo()).thenReturn(channelInfo);
        ChannelInfo result = siriusxmForYouPresenterImpl.getCurrentChannelInfo();
        Assert.assertEquals(channelInfo, result);
    }

    /**
     * @brief Method to test tune to channel.
     */
    @Test
    public void testTuneChannel() throws Exception {
        when(mSiriusxmForYouModel.tuneChannel(anyLong())).thenReturn(0);

        int result = siriusxmForYouPresenterImpl.tuneChannel(0L);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test play confirmation tone.
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmForYouPresenterImpl.playConfirmationTone(0);
    }

    /**
     * @brief Method to test get subscribe modal.
     */
    @Test
    public void testGetSubscribeModal() throws Exception {
        when(mSiriusxmForYouModel.getSubscribeModal()).thenReturn(0);

        int result = siriusxmForYouPresenterImpl.getSubscribeModal();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test get upsell modal.
     */
    @Test
    public void testGetUpSellModal() throws Exception {
        when(mSiriusxmForYouModel.getUpSellModal()).thenReturn(0);

        int result = siriusxmForYouPresenterImpl.getUpSellModal();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test play sound effect tone.
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        siriusxmForYouPresenterImpl.playSoundEffect(0);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        siriusxmForYouPresenterImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test play alert sound tone.
     */
    @Test
    public void testPlayAlert() throws Exception {
        siriusxmForYouPresenterImpl.playAlert(0);
    }

    /**
     * @brief Method to test get image uri string.
     */
    @Test
    public void testGetImageUriString() throws Exception {
        when(mSiriusxmForYouModel.getImageUriString(anyInt(), anyLong())).thenReturn(null);

        Uri result = siriusxmForYouPresenterImpl.getImageUriString(0, 0L);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get signal state.
     */
    @Test
    public void testGetSignalState() throws Exception {
        when(mSiriusxmForYouModel.getSignalState()).thenReturn(true);

        boolean result = siriusxmForYouPresenterImpl.getSignalState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test get for you list.
     */
    @Test
    public void testGetForYouList() throws Exception {
        siriusxmForYouPresenterImpl.getForYouList();
    }

    /**
     * @brief Method to test notify adapter.
     */
    @Test
    public void testOnNotifyAdapter() throws Exception {
        siriusxmForYouPresenterImpl.onNotifyAdapter();
    }

    /**
     * @brief Method to test notify for you list.
     */
    @Test
    public void testOnNotifyForYouList() throws Exception {
        siriusxmForYouPresenterImpl.onNotifyForYouList(forYouInfos);
    }

    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField=siriusxmForYouPresenterImpl.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(siriusxmForYouPresenterImpl,field);
    }

    /**
     * @brief Method to test getChannelNumberInHmiData.
     */
    @Test
    public void test_getChannelNumberInHmiData() throws Exception {
        siriusxmForYouPresenterImpl.getChannelNumberInHmiData();
    }

    /**
     * @brief Method to test getTabIndex.
     */
    @Test
    public void test_getTabIndex() throws Exception {
        siriusxmForYouPresenterImpl.getTabIndex();
    }

}

