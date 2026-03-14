/**
 * @file        SiriusxmDirectTuneModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmLinearTunerModelImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson, Sridharan
 */
package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmLinearTunerPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for SiriusxmLinearTunerModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class,SiriusxmLinearTunerModelImpl.class
        ,SiriusxmHmiServiceInterface.class, LogUtility.class})
public class SiriusxmLinearTunerModelImplTest {

    /**
     * Variable to store object of ISiriusxmLinearTunerPresenter.
     */
    @Mock
    private ISiriusxmLinearTunerPresenter mSiriusxmLinearTunerPresenter;

    /**
     * Variable to store object of SiriusxmLinearTunerModelImpl.
     */
    @InjectMocks
    SiriusxmLinearTunerModelImpl mSiriusxmLinearTunerModelImpl;

    /**
     * Variable to store mock object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store mock object of RadioHmiServiceInterface.
     */
    @Mock
    private RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to keep the list of channel info.
     */
    List<ChannelInfo> mChannelInfoList = new ArrayList<>();

    /**
     * Variable to store mock object of ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        MockitoAnnotations.initMocks(this);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(mSiriusxmLinearTunerModelImpl, "mLogUtility", logUtility);
        MediaBaseModelImpl model = mSiriusxmLinearTunerModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @brief Method to test getChannelList returns null value.
     */
    @Test
    public void test_getChannelList_assertNull() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito.spy(new SiriusxmLinearTunerModelImpl(
                mSiriusxmLinearTunerPresenter));
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mChannelInfoList.add(mChannelInfo);
        spyData.setChannelList(mChannelInfoList);
        when(spyData.getChannelList()).thenReturn(mChannelInfoList);
        List<ChannelInfo> channelInfoList = spyModel.getSiriusxmHmiData().getChannelList();
        assertEquals(channelInfoList,spyModel.getSiriusxmHmiData().getChannelList());
    }

    /**
     * @Test Method to test getChannelList() method returns not null value.
     */
    @Test
    public void test_getChannelList_notNull() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mChannelInfoList.add(mChannelInfo);
        spyData.setChannelList(mChannelInfoList);
        when(spyData.getChannelList()).thenReturn(mChannelInfoList);
        assertNotNull(mChannelInfoList);
    }

    /**
     * @brief Method to test getChannelList() calls onNotifyGetChannelListSuccess() at least once.
     */
    @Test
    public void test_getChannelList_ForVerify() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mChannelInfoList.add(mChannelInfo);
        spyData.setChannelList(mChannelInfoList);
        when(spyData.getChannelList()).thenReturn(mChannelInfoList);
        mSiriusxmLinearTunerModelImpl.getChannelList(true);
        mSiriusxmLinearTunerPresenter
                .onNotifyGetChannelListSuccess(mChannelInfoList);
        verify(mSiriusxmLinearTunerPresenter,atLeastOnce())
                .onNotifyGetChannelListSuccess(mChannelInfoList);
    }

    /**
     * @brief Method to test getChannelList() calls onNotifyGetChannelListFailure() at least once.
     */
    @Test
    public void test_getChannelList_ForNull() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        spyData.setChannelList(null);
        when(spyData.getChannelList()).thenReturn(null);
        mSiriusxmLinearTunerModelImpl.getChannelList(true);
        verify(mSiriusxmLinearTunerPresenter,atLeastOnce())
                .onNotifyGetChannelListFailure(MediaConstants.MSG_LT_FAILED_GETTING_LIST);
    }

    /**
     * @brief Method to test tuneChannel() for verifying.
     */
    @Test
    public void test_tuneChannel_ForVerify() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface(
                mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(20)).thenReturn(0);
        spyModel.tuneChannel(20);
        verify(spyModel, atLeastOnce()).tuneChannel(20);
    }

    /**
     * @brief Method to test tuneChannel() for valid channel number.
     */
    @Test
    public void test_tuneChannel_ForValidChannel() {
        mSiriusxmLinearTunerModelImpl.tuneChannel(20);
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface(
                mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(20)).thenReturn(1);
        int status = spyInterface.tuneChannel(20);
        mSiriusxmLinearTunerPresenter.onNotifyTuneChannelStatus(status);
        verify(mSiriusxmLinearTunerPresenter, atLeastOnce()).onNotifyTuneChannelStatus(1);
    }

    /**
     * @brief Method to test tuneChannel() for invalid channel number.
     */
    @Test
    public void test_tuneChannel_ForInvalidChannel() {
        mSiriusxmLinearTunerModelImpl.tuneChannel(2012);
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface(
                mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(2012)).thenReturn(0);
        int status = spyInterface.tuneChannel(2012);
        mSiriusxmLinearTunerPresenter.onNotifyTuneChannelStatus(status);
        verify(mSiriusxmLinearTunerPresenter, atLeastOnce()).onNotifyTuneChannelStatus(status);
    }

    /**
     * @brief Method to test getImageUriString() for null value.
     */
    @Test
    public void test_getImageUriString() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1))
                .thenReturn(null);
        mSiriusxmLinearTunerModelImpl.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1);
        assertEquals(null,
                spyInterface.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1));
    }

    /**
     * @brief Method to test showUpsellModal() for success api value.
     */
    @Test
    public void test_showUpsellModal_Success() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showUpsellModal())
                .thenReturn(1);
        mSiriusxmLinearTunerModelImpl.showUpsellModal();
        assertEquals(1,
                spyInterface.showUpsellModal());
    }

    /**
     * @brief Method to test showUpsellModal() for failure api value.
     */
    @Test
    public void test_showUpsellModal_Fail() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showUpsellModal())
                .thenReturn(0);
        mSiriusxmLinearTunerModelImpl.showUpsellModal();
        assertEquals(0,
                spyInterface.showUpsellModal());
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        mSiriusxmLinearTunerModelImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test showSubscriptionModal() for success api value.
     */
    @Test
    public void test_showSubscriptionModal_Success() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showSubscriptionModal())
                .thenReturn(1);
        mSiriusxmLinearTunerModelImpl.showSubscriptionModal();
        assertEquals(1,
                spyInterface.showSubscriptionModal());
    }

    /**
     * @brief Method to test showSubscriptionModal() for failure api value.
     */
    @Test
    public void test_showSubscriptionModal_Fail() {
        SiriusxmLinearTunerModelImpl spyModel = Mockito
                .spy(new SiriusxmLinearTunerModelImpl(mSiriusxmLinearTunerPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showSubscriptionModal())
                .thenReturn(0);
        mSiriusxmLinearTunerModelImpl.showSubscriptionModal();
        assertEquals(0,
                spyInterface.showSubscriptionModal());
    }

    /**
     * @brief Method to test getSignalState.
     */
    @Test
    public void test_getSignalState() throws Exception {
        when(mSiriusxmLinearTunerModelImpl.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        mSiriusxmLinearTunerModelImpl.getSignalState();
    }

    /**
     * @brief Method to test setFindLowestHighlightIndexStatus.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatus() throws Exception {
        when(mSiriusxmLinearTunerModelImpl.
                getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mSiriusxmLinearTunerModelImpl.setFindLowestHighlightIndexStatus(true);
    }

    /**
     * @brief Method to test getMetaDataByChannelNumber.
     */
    @Test
    public void test_getMetaDataByChannelNumber() throws Exception {
        when(mSiriusxmLinearTunerModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        mSiriusxmLinearTunerModelImpl.getMetaDataByChannelNumber(1);
    }

    /**
     * @brief Method to test notifyEvent.
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyEvent() throws Exception {
        Object data = mock(Object.class);
        mSiriusxmLinearTunerModelImpl.notifyEvent(1,data);
    }

}