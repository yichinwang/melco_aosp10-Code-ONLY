/**
 * @file       SiriusxmRelatedContentPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmRelatedContentPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmRelatedContentModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmRelatedContentModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmRelatedContentView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmRelatedContentFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test for SiriusxmRelatedContentPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, SiriusxmRelatedContentPresenterImpl.class,
                LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmRelatedContentPresenterImplTest {

    /**
     * Variable to store object of SiriusxmRelatedContentPresenterImpl.
     */
    @InjectMocks
    SiriusxmRelatedContentPresenterImpl mSiriusxmRelatedContentPresenterImpl;

    /**
     * Variable to store object of SiriusxmRelatedContentModelImpl.
     */
    @Mock
    SiriusxmRelatedContentModelImpl mSiriusxmRelatedContentModelImpl;

    /**
     * Variable to store object of ISiriusxmRelatedContentView.
     */
    @Mock
    ISiriusxmRelatedContentView mSiriusxmRelatedContentView;

    /**
     * Variable to store the related channel list.
     */
    @Mock
    List<ChannelInfo> mChannelList;

    /**
     * Variable to store RelatedContentViewHolder.
     */
    @Mock
    SiriusxmRelatedContentFragment.RelatedContentAdapter.RelatedContentViewHolder mRelatedContentViewHolder;

    /**
     * Variable to store LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * Variable to store mRelatedChannelList.
     */
    @Mock
    List<ChannelInfo> mRelatedChannelList;

    /**
     * @brief Method to invoke constructor of SiriusxmRelatedPresenterImpl.
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmRelatedContentPresenterImpl.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mChannelList = new ArrayList<>();
        ChannelInfo channelInfo1 = new ChannelInfo();
        ChannelInfo channelInfo2 = new ChannelInfo();
        channelInfo1.setChannelNumber(100);
        channelInfo1.setChannelCategory("Pop");
        channelInfo1.setChannelDescription("Pop music");
        channelInfo1.setCategoryBackground("Uri");
        channelInfo1.setChannelIndex(100);
        channelInfo1.setChannelLogoUri("Uri");
        channelInfo1.setDisplayChannelName("Pop Hits");
        mChannelList.add(channelInfo1);
        channelInfo2.setChannelLogoUri(null);
        mChannelList.add(channelInfo2);
    }

    /**
     * @brief Method to test constructor.
     */
    @Test
    public void test_SiriusxmRelatedContentPresenterImpl() {
        mSiriusxmRelatedContentPresenterImpl = new SiriusxmRelatedContentPresenterImpl(mSiriusxmRelatedContentView);
    }

    /**
     * @brief Method to test getRelatedChannelList() to verify.
     */
    @Test
    public void test_getRelatedChannelList_ForVerify() {
        mSiriusxmRelatedContentPresenterImpl.getRelatedChannelList();
    }

    /**
     * @brief Method to test the getRelatedChannelList() returns Success.
     */
    @Test
    public void test_getRelatedChannelList_ForSuccess() {
        when(mSiriusxmRelatedContentPresenterImpl.getRelatedChannelList()).thenReturn
                (SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS,
                mSiriusxmRelatedContentPresenterImpl.getRelatedChannelList());
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSiriusxmRelatedContentPresenterImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test showKeySenseMutePopup.
     */
    @Test
    public void test_showKeySenseEntertainmentMutePopup() throws Exception {
        when(mSiriusxmRelatedContentPresenterImpl.getKeySenseValue()).thenReturn(1);
        mSiriusxmRelatedContentPresenterImpl.onItemClick(2);
    }

    /**
     * @brief Method to test the getRelatedChannelList() returns Failure.
     */
    @Test
    public void test_getRelatedChannelList_ForFailure() {
        when(mSiriusxmRelatedContentPresenterImpl.getRelatedChannelList()).thenReturn
                (SiriusxmConstants.ApiResult.RESULT_FAIL);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_FAIL,
                mSiriusxmRelatedContentPresenterImpl.getRelatedChannelList());
    }

    /**
     * @brief Method to test tuneChannel() to verify.
     */
    @Test
    public void test_tuneChannel() {
        Whitebox.setInternalState(mSiriusxmRelatedContentPresenterImpl,
                "mRelatedChannelList", mChannelList);
        ChannelInfo channelInfo = mock(ChannelInfo.class);
        mSiriusxmRelatedContentPresenterImpl.tuneChannel(1);
    }

    /**
     * @brief Method to test the onBindRelatedViewHolderAtPosition() for verify.
     */
    @Test
    public void test_onBindRelatedViewHolderAtPosition() {
        when(mRelatedChannelList.get(1)).thenReturn(mChannelInfo);
        mSiriusxmRelatedContentPresenterImpl.onBindRelatedViewHolderAtPosition(1,
                mRelatedContentViewHolder, 1);
    }

    /**
     * @brief Method to test the handlerContextualBanner() for verify.
     */
    @Test
    public void test_handlerContextualBanner() throws Exception {
        Whitebox.invokeMethod(mSiriusxmRelatedContentPresenterImpl,"handlerContextualBanner",
                mRelatedContentViewHolder,mChannelInfo);
    }

    /**
     * @brief Method to test setChannelList() for verify.
     */
    @Test
    public void test_setChannelList_ForVerify() {
        mSiriusxmRelatedContentPresenterImpl.setChannelList(mChannelList);
    }

    /**
     * @brief Method to test getSignalState().
     */
    @Test
    public void test_getSignalState() {
        mSiriusxmRelatedContentPresenterImpl.getSignalState();
    }

    /**
     * @brief Method to test getCurrentChannelInfo().
     */
    @Test
    public void test_getCurrentChannelInfo() {
        mSiriusxmRelatedContentPresenterImpl.getCurrentChannelInfo();
    }

    /**
     * @brief Method to test getUpSellModal().
     */
    @Test
    public void test_getUpSellModal() {
        mSiriusxmRelatedContentPresenterImpl.getUpSellModal();
    }

    /**
     * @brief Method to test getSubscribeModal().
     */
    @Test
    public void test_getSubscribeModal() {
        mSiriusxmRelatedContentPresenterImpl.getSubscribeModal();
    }

    /**
     * @brief Method to test channelListSize().
     */
    @Test
    public void test_channelListSize() {
        mSiriusxmRelatedContentPresenterImpl.channelListSize();
    }

    /**
     * @brief Method to test updateTuneKnobDetails().
     */
    @Test
    public void test_updateTuneKnobDetails() throws NoSuchFieldException {
        mSiriusxmRelatedContentPresenterImpl.updateTuneKnobDetails(1,true);
    }

    /**
     * @brief Method to test checkSubscription().
     */
    @Test
    public void test_checkSubscription() throws Exception {
        Whitebox.invokeMethod(mSiriusxmRelatedContentPresenterImpl,
                "checkSubscription",mChannelInfo);
    }

    /**
     * @brief Method to test setClickForIsSubscribed().
     */
    @Test
    public void test_setClickForIsSubscribed() throws Exception {
        Long channelNumber = mock(Long.class);
        Whitebox.invokeMethod(mSiriusxmRelatedContentPresenterImpl,
                "setClickForIsSubscribed",channelNumber);
    }

    /**
     * @brief Method to test setClickForIsFreeToAir().
     */
    @Test
    public void test_setClickForIsFreeToAir() throws Exception {
        Long channelNumber = mock(Long.class);
        Whitebox.invokeMethod(mSiriusxmRelatedContentPresenterImpl,
                "setClickForIsFreeToAir",channelNumber);
    }
}
