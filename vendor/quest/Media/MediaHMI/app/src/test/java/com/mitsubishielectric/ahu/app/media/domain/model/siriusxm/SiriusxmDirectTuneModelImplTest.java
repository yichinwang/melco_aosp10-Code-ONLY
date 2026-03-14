/**
 * @file        SiriusxmDirectTuneModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmDirectTuneModelImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmDirectTunePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmDirectTuneModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmDirectTuneModelImplTest {

    /**
     * Variable to store mock object of ISiriusxmDirectTuneModelImpl.
     */
    @Mock
    private ISiriusxmDirectTunePresenter mSiriusxmTuneControlPresenter;

    /**
     * Variable to store mock object of ChannelInfo.
     */
    @Mock
    private ChannelInfo mChannelInfo;

    /**
     * Variable to store mock object of MetadataInfo.
     */
    @Mock
    private MetadataInfo mMetadataInfo;

    /**
     * Variable to store mock object of MetaData.
     */
    @Mock
    private MetaData mMetaData;

    /**
     * Variable to store channel List.
     */
    private List<ChannelInfo> mChannelList = new ArrayList<>();

    /**
     * variable to store mock object of SiriusxmDirectTuneModelImpl.
     */
    @InjectMocks
    private SiriusxmDirectTuneModelImpl mSiriusxmDirectTuneModelImpl;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @InjectMocks
    private SiriusxmHmiData mSiriusxmHmiData;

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
     * Variable to store mock object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;


    /**
     * @brief Method to be called before a test case.
     * @throws Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        mSiriusxmDirectTuneModelImpl = new SiriusxmDirectTuneModelImpl();
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn
                (mSiriusxmHmiData);
        when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()).thenReturn
                (mRadioHmiServiceInterface);

        Field field=mSiriusxmDirectTuneModelImpl.getClass().getDeclaredField("mChannelList");
        field.setAccessible(true);

        field.set(mSiriusxmDirectTuneModelImpl,mChannelList);
    }

    /**
     * @brief Method to test checkChannelAvailabilty handles Exception.
     */
    @Test
    public void test_checkChannelAvailability() {
        mSiriusxmDirectTuneModelImpl.checkChannelAvailability(1);
    }

    /**
     * @brief Method to test getChannelList() returns channel list.
     */
    @Test
    public void test_getChannelList_NotNull() {
        mChannelList.add(mChannelInfo);
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiData spyInterafce = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterafce);
        when(spyInterafce.getChannelList()).thenReturn(mChannelList);
        mSiriusxmDirectTuneModelImpl.initializeChannelList();
        spyInterafce.setChannelList(mChannelList);
        assertEquals(mChannelList, spyInterafce.getChannelList());
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        int keySenseValue = mSiriusxmDirectTuneModelImpl.getKeySenseValue();
        assertEquals(keySenseValue, 0);
    }

    /**
     * @brief Method to test getChannelList() returns Null
     */
    @Test
    public void test_getChannelList_Null() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiData spyInterafce = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterafce);
        when(spyInterafce.getChannelList()).thenReturn(null);
        assertEquals(null, spyInterafce.getChannelList());
    }

    /**
     * @brief Method to test getChannelList() is called atleast once.
     */
    @Test
    public void test_getChannelList_ForVerify() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiData spyInterafce = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterafce);
        when(spyInterafce.getChannelList()).thenReturn(null);
        spyModel.initializeChannelList();
        verify(spyInterafce, atLeastOnce()).getChannelList();
    }

    /**
     * @brief Method to test tuneChannel() is called atleast once.
     */
    @Test
    public void test_tuneChannel() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneChannel(20);
        verify(spyInterface, atLeastOnce()).tuneChannel(20);
    }

    /**
     * @brief Method to test tuneChannel() is returning default status.
     */
    @Test
    public void test_tuneChannel_ForEmpty() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(20)).thenReturn(0);
        assertEquals(0, spyModel.tuneChannel(20));
    }

    /**
     * @brief Method to test tuneChannel() tunes the desired Channel.
     */
    @Test
    public void test_tuneChannel_ForTuning() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(10)).thenReturn(10);
        assertEquals(10, spyModel.tuneChannel(10));
    }

    /**
     * @brief Method to test tuneChannel() with channel zero case.
     */
    @Test
    public void test_tuneChannel_forChannelZero() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(0)).thenReturn(0);
        assertEquals(0, spyModel.tuneChannel(0));
    }

    /**
     * @brief Method to test tuneChannel() with maximum channel value.
     */
    @Test
    public void test_tuneChannel_withMaxValue() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(9999)).thenReturn(9999);
        assertEquals(9999, spyModel.tuneChannel(9999));
    }

    /**
     * @brief Method to test getCurrentChannelInfo() is obtained the current channel info.
     */
    @Test
    public void test_getCurrentChannelInfo() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        mSiriusxmDirectTuneModelImpl.getCurrentChannelInfo();
        assertEquals(mChannelInfo, spyInterface.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() returns Null.
     */
    @Test
    public void test_getCurrentChannelInfo_ForNull() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentChannelInfo()).thenReturn(null);
        spyModel.getCurrentChannelInfo();
        assertEquals(null, spyInterface.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getChannelInfo() is not null.
     */
    @Test
    public void test_getChannelInfo_NotNull() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mChannelList.add(mChannelInfo);
        spyData.setChannelList(mChannelList);
        when(spyData.getChannelList()).thenReturn(mChannelList);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        mSiriusxmDirectTuneModelImpl.getChannelInfo(0, 1);
        assertEquals(mChannelInfo, spyInterface.getCurrentChannelInfo());
        verify(spyInterface, atLeastOnce()).getCurrentChannelInfo();

    }


    /**
     * @brief Method to test getChannelInfo() if null.
     */
    @Test
    public void test_getChannelInfo_ForNull() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mChannelList.add(mChannelInfo);
        spyData.setChannelList(mChannelList);
        when(spyData.getChannelList()).thenReturn(mChannelList);
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentChannelInfo()).thenReturn(null);
        mSiriusxmDirectTuneModelImpl.getChannelInfo(0, 0);
        assertEquals(null, spyInterface.getCurrentChannelInfo
                ());
    }

    /**
     * @brief     Method to test predictive keypad returns the desired number list.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_predictiveKeypad() throws NoSuchFieldException, IllegalAccessException {
        List<ChannelInfo> mList = new ArrayList<>();
        List<Integer> keypadNos = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(1, 105,
                "SiriusHits", "Dummy", true);
        Field field = mSiriusxmDirectTuneModelImpl.getClass()
                .getDeclaredField("mChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTuneModelImpl, mList);
        mList.add(channelInfo);
        Field field1 = mSiriusxmDirectTuneModelImpl.getClass()
                .getDeclaredField("mKeypadNumbers");
        field1.setAccessible(true);
        field1.set(mSiriusxmDirectTuneModelImpl, keypadNos);
        assertEquals(keypadNos, mSiriusxmDirectTuneModelImpl.predictiveKeypad("10"));
    }

    /**
     * @brief     Method to test nearChannelFinder() for next channel info.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nearChannelFinder_ForNext() throws IllegalAccessException,
            NoSuchFieldException {
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(254,
                254, "Sirius Hits1", "This is for test", true);
        ChannelInfo channelInfo1 = new ChannelInfo(256,
                256, "Sirius Hits1", "This is for test", true);
        Field field = mSiriusxmDirectTuneModelImpl.getClass()
                .getDeclaredField("mChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTuneModelImpl, mList);
        mList.add(channelInfo);
        mList.add(channelInfo1);
        mSiriusxmDirectTuneModelImpl.nearChannelFinder("254", 1);
        assertEquals(254, mSiriusxmDirectTuneModelImpl
                .nearChannelFinder("254", 10));
    }

    /**
     * @brief     Method to test nearChannelFinder() for previous channel info.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nearChannelFinder_ForPrev() throws IllegalAccessException,
            NoSuchFieldException {
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(253,
                253, "Sirius Hits1", "This is for test", true);
        ChannelInfo channelInfo1 = new ChannelInfo(256,
                256, "Sirius Hits1", "This is for test", true);
        Field field = mSiriusxmDirectTuneModelImpl.getClass()
                .getDeclaredField("mChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTuneModelImpl, mList);
        mList.add(channelInfo);
        mList.add(channelInfo1);
        mSiriusxmDirectTuneModelImpl.nearChannelFinder("254", 1);
        assertEquals(253, mSiriusxmDirectTuneModelImpl
                .nearChannelFinder("254", 10));
    }


    /**
     * @brief Method to test nearChannelFinder() throws Exception.
     */
    @Test
    public void test_nearChannelFinder_ForException() {
        assertEquals(MediaConstants.ITEM_INVALID, mSiriusxmDirectTuneModelImpl
                .nearChannelFinder("104.4", 3));
    }

    /**
     * @brief Method to test nearChannelFinder() for ChannelNumber is empty.
     */
    @Test
    public void test_nearChannelFinder_ForEmptyChannelNo() {
        assertEquals(MediaConstants.ITEM_INVALID, mSiriusxmDirectTuneModelImpl
                .nearChannelFinder(null, 2));
    }

    /**
     * @brief Method to test nearChannelFinder() for invalid Channel number.
     */
    @Test
    public void test_nearChannelFinder_ForInvalidChannelNo() {
        assertEquals(MediaConstants.ITEM_INVALID, mSiriusxmDirectTuneModelImpl
                .nearChannelFinder("2014", 3));
    }

    /**
     * @brief     Method to test nearChannelFinder() for valid channel number.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_nearChannelFinder_ForValidChannelNo() throws NoSuchFieldException,
            IllegalAccessException {
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo(254,
                254, "Sirius Hits1", "This is for test", true);
        Field field = mSiriusxmDirectTuneModelImpl.getClass()
                .getDeclaredField("mChannelList");
        field.setAccessible(true);
        field.set(mSiriusxmDirectTuneModelImpl, mList);
        mList.add(channelInfo);
        assertEquals(254, mSiriusxmDirectTuneModelImpl
                .nearChannelFinder("254", 1));
    }

    /**
     * @brief Method to test getCurrentMetaData() is obtained the current meta data info.
     */
    @Test
    public void test_getCurrentMetaData() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentMetaData()).thenReturn(mMetadataInfo);
        mSiriusxmDirectTuneModelImpl.getCurrentMetaData();
        assertEquals(mMetadataInfo, spyInterface.getCurrentMetaData());
    }

    /**
     * @brief Method to test getCurrentMetaData() returns Null.
     */
    @Test
    public void test_getCurrentMetaData_ForNull() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentMetaData()).thenReturn(null);
        spyModel.getCurrentMetaData();
        assertEquals(null, spyInterface.getCurrentMetaData());
    }

    /**
     * @brief Method to test getImageUriString() for null value.
     */
    @Test
    public void test_getImageUriString() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1))
                .thenReturn(null);
        mSiriusxmDirectTuneModelImpl.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1);
        assertEquals(null,
                spyInterface.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1));
    }

    /**
     * @brief Method to test getMetaDataByChannelNumber() is obtained the current meta data info.
     */
    @Test
    public void test_getMetaDataByChannelNumber() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getMetaDataByChannelNumber(1, true)).thenReturn(mMetaData);
        mSiriusxmDirectTuneModelImpl.getMetaDataByChannelNumber(1);
        assertEquals(mMetaData, spyInterface.getMetaDataByChannelNumber(1, true));
    }

    /**
     * @brief Method to test getMetaDataByChannelNumber() returns Null.
     */
    @Test
    public void test_getMetaDataByChannelNumber_ForNull() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getMetaDataByChannelNumber(1, true)).thenReturn(null);
        spyModel.getMetaDataByChannelNumber(1);
        assertEquals(null, spyInterface.getMetaDataByChannelNumber(1,true));
    }

    /**
     * @brief Method to test showUpsellModal() for success api value.
     */
    @Test
    public void test_showUpsellModal_Success() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showUpsellModal())
                .thenReturn(1);
        mSiriusxmDirectTuneModelImpl.showUpsellModal();
        assertEquals(1,
                spyInterface.showUpsellModal());
    }

    /**
     * @brief Method to test showUpsellModal() for failure api value.
     */
    @Test
    public void test_showUpsellModal_Fail() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showUpsellModal())
                .thenReturn(0);
        mSiriusxmDirectTuneModelImpl.showUpsellModal();
        assertEquals(0,
                spyInterface.showUpsellModal());
    }

    /**
     * @brief Method to test showSubscriptionModal() for success api value.
     */
    @Test
    public void test_showSubscriptionModal_Success() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showSubscriptionModal())
                .thenReturn(1);
        mSiriusxmDirectTuneModelImpl.showSubscriptionModal();
        assertEquals(1,
                spyInterface.showSubscriptionModal());
    }

    /**
     * @brief Method to test showSubscriptionModal() for failure api value.
     */
    @Test
    public void test_showSubscriptionModal_Fail() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.showSubscriptionModal())
                .thenReturn(0);
        mSiriusxmDirectTuneModelImpl.showSubscriptionModal();
        assertEquals(0,
                spyInterface.showSubscriptionModal());
    }

    /**
     * @brief Method to test getSignalState.
     */
    @Test
    public void test_getSignalState() { ;
        mSiriusxmDirectTuneModelImpl.getSignalState();
    }

    /**
     * @brief Method to test setFindLowestHighlightIndexStatus.
     */
    @Test
    public void test_setFindLowestHighlightIndexStatus() { ;
        mSiriusxmDirectTuneModelImpl.setFindLowestHighlightIndexStatus(true);
    }

    /**
     * @brief Method to test getBlockExplicitStatus.
     */
    @Test
    public void test_getBlockExplicitStatus() { ;
        mSiriusxmDirectTuneModelImpl.getBlockExplicitStatus();
    }

    /**
     * @brief Method to test stopDirectTuneLiveUpdate.
     */
    @Test
    public void test_stopDirectTuneLiveUpdate() { ;
        mSiriusxmDirectTuneModelImpl.stopDirectTuneLiveUpdate();
    }

    /**
     * @brief Method to test getBlockExplicitPopupStatus.
     */
    @Test
    public void test_getBlockExplicitPopupStatus() { ;
        mSiriusxmDirectTuneModelImpl.getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to test getStoredCurrentChannelInfo.
     */
    @Test
    public void test_getStoredCurrentChannelInfo() { ;
        mSiriusxmDirectTuneModelImpl.getStoredCurrentChannelInfo();
    }

    /**
     * @brief Method to test getChannelInfoForDirectTune.
     */
    @Test
    public void test_getChannelInfoForDirectTune() { ;
        mSiriusxmDirectTuneModelImpl.getChannelInfoForDirectTune();
    }

    /**
     * @brief Method to test getCurrentChannelAvailability.
     */
    @Test
    public void test_getCurrentChannelAvailability() { ;
        mSiriusxmDirectTuneModelImpl.getCurrentChannelAvailability();
    }

}
