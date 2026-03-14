/**
 * @file        SiriusxmSubCategoryModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmBrowseSuperCategoryPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */
package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.BrowseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSubCategoryPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSubCategoryPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmSubCategoryModelImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmSubCategoryModelImpl.class, ServiceInterfaceManager.class,
        LogUtility.class, MediaKeySenseManager.class})
public class SiriusxmSubCategoryModelImplTest {

    /**
     * Variable to store object of ISiriusxmSubCategoryPresenter.
     */
    @Mock
    ISiriusxmSubCategoryPresenter mSiriusxmSubCategoryPresenter;

    /**
     * Variable to store object of IMediaBasePresenter.
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryModel.
     */
    @Mock
    ArrayList<Integer> mEventList;

    /**
     * Variable to store object of SiriusxmSubCategoryModelImpl.
     */
    @InjectMocks
    SiriusxmSubCategoryModelImpl siriusxmSubCategoryModelImpl;

    /**
     * Variable to store object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store object of RadioHmiServiceInterface.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Member variable for keeping the value for LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value for MediaKeySenseManager
     */
    @Mock
    MediaKeySenseManager mMediaKeySenseManager;

    /**
     * Variable to store channel List.
     */
    private List<ChannelInfo> mChannelList = new ArrayList<>();

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        TestUtils.setFieldValue("mSiriusxmSubCategoryPresenter", siriusxmSubCategoryModelImpl, mSiriusxmSubCategoryPresenter);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()).thenReturn
                (mRadioHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
    }

    /**
     * @brief Method to test  notify filteredChannelList is invoked properly.
     */
    @Test
    public void test_NotifyEvent_filteredChannelList() throws Exception {
        try {
            Field stepExprField = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprField, mLogUtility);
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        BrowseChannelInfo browseChannelInfo = new BrowseChannelInfo();
        siriusxmSubCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILTERED_CHANNEL_LIST, browseChannelInfo);
    }

    /**
     * @brief Method to test  notify default case is invoked properly.
     */
    @Test
    public void test_NotifyEvent_Unknown() throws Exception {
        BrowseChannelInfo browseChannelInfo = new BrowseChannelInfo();
        siriusxmSubCategoryModelImpl.notifyEvent(0, browseChannelInfo);
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
        PowerMockito.mockStatic(MediaKeySenseManager.class);
        mMediaKeySenseManager = PowerMockito.mock(MediaKeySenseManager.class);
        when(MediaKeySenseManager.getInstance()).thenReturn(mMediaKeySenseManager);
        siriusxmSubCategoryModelImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test  notify default case is invoked properly.
     */
    @Test
    public void test_NotifyEvent_ChannelChange() throws Exception {
        try {
            Field stepExprField = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprField, mLogUtility);
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        ChannelInfo channelInfo = new ChannelInfo();
        BrowseChannelInfo browseChannelInfo = new BrowseChannelInfo();
        siriusxmSubCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,channelInfo);
    }

    /**
     * @brief Method to test get GetCurrentChannelInfo returns non null value .
     */
    @Test
    public void test_GetCurrentChannelInfo() throws Exception {
        ChannelInfo channelInfo = new ChannelInfo();
        when(siriusxmHmiServiceInterface.getCurrentChannelInfo()).thenReturn(channelInfo);
        ChannelInfo result = siriusxmSubCategoryModelImpl.getCurrentChannelInfo();
        Assert.assertEquals(channelInfo, result);
    }

    /**
     * @brief Method to test tune channels invocation is scuccess.
     */
    @Test
    public void testTuneChannel() throws Exception {
        SiriusxmSubCategoryModelImpl spyModel = Mockito.spy(new SiriusxmSubCategoryModelImpl(
                mSiriusxmSubCategoryPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        try {
            Field stepExprField = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprField, mLogUtility);
            Field stepExprFieldRadio = RadioHmiServiceInterface.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(spyInterafce, stepExprFieldRadio, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        SiriusxmHmiServiceInterface siriSpyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(siriSpyInterafce);
    }

    /**
     * @brief Method to test get GetSuperCategoryList returns non null value .
     */
    @Test
    public void testGetImageUriString() throws Exception {
        Uri result = siriusxmSubCategoryModelImpl.getImageUriString(0, 0L);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get GetSuperCategoryList returns non null value .
     */
    @Test
    public void testGetFilteredChannelList() throws Exception {
        siriusxmSubCategoryModelImpl.getFilteredChannelList("superCategoryName", "categoryName");
    }

    /**
     * @brief Method to test play Confirmation tune success .
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmSubCategoryModelImpl.playConfirmationTone(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test PlaySoundEffect success .
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        siriusxmSubCategoryModelImpl.playSoundEffect(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_ONE);
    }

    /**
     * @brief Method to test play alert tone success .
     */
    @Test
    public void testPlayAlertTone() throws Exception {
        siriusxmSubCategoryModelImpl.playAlert(MediaConstants.ConfirmationTones.CONFIRMATION_TONE_TWO);
    }

    /**
     * @brief Method to test play Confirmation tune invalid .
     */
    @Test
    public void test_play_confirmation_tone_invalid() {
        siriusxmSubCategoryModelImpl.playConfirmationTone(9);
    }

    /**
     * @brief Method to test PlaySoundEffect invalid .
     */
    @Test
    public void test_play_sound_effect_invalid() {
        siriusxmSubCategoryModelImpl.playSoundEffect(9);
    }

    /**
     * @brief Method to test play alert tone invalid .
     */
    @Test
    public void test_play_alert_tone_invalid() {
        siriusxmSubCategoryModelImpl.playAlert(9);
    }

    /**
     * @brief Method to test get GetSuperCategoryList returns non null value .
     */
    @Test
    public void testGetCategoryRecyclerState() throws Exception {
        Parcelable result = siriusxmSubCategoryModelImpl.getCategoryRecyclerState("type");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get GetSuperCategoryList returns non null value .
     */
    @Test
    public void testSetCategoryRecyclerState() throws Exception {
        siriusxmSubCategoryModelImpl.setCategoryRecyclerState("type", null);
    }

    /**
     * @brief Method to test set channel number.
     */
    @Test
    public void test_setChannelNumber() throws Exception {
        long channelNumber = 20;
        siriusxmSubCategoryModelImpl.setChannelNumberInHmiData(channelNumber);
        when(mSiriusxmHmiData.getChannelNumber()).thenReturn(channelNumber);
        long result = siriusxmSubCategoryModelImpl.getChannelNumberInHmiData();

        Assert.assertEquals(channelNumber,result);
    }

    /**
     * @brief Method to test getupsell modal.
     */
    @Test
    public void test_get_upsell_modal() throws Exception {
        when(siriusxmSubCategoryModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmSubCategoryModelImpl.getUpSellModal();
    }

    /**
     * @brief Method to test subscribe modal.
     */
    @Test
    public void test_get_subscribe_modal() throws Exception {
        when(siriusxmSubCategoryModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmSubCategoryModelImpl.getSubscribeModal();
    }

    /**
     * @brief Method to test signal state.
     */
    @Test
    public void test_get_signal_state() throws Exception {
        when(siriusxmSubCategoryModelImpl.
                getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
        siriusxmSubCategoryModelImpl.getSignalState();
    }

    /**
     * @brief Method to test NotifyEventChannelListChange is invoked properly.
     */
    @Test
    public void testNotifyEvent_channel_list_change_event() throws Exception {
        boolean data = true;
        when(siriusxmSubCategoryModelImpl.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        siriusxmSubCategoryModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT, data);
    }

    /**
     * @brief Method to test NotifyEventSignalState is invoked properly.
     */
    @Test
    public void testNotifyEvent_signal_state() throws Exception {
        boolean data = true;
        try {
            Field stepExprField = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mLogUtility");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprField, mLogUtility);
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class.getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(siriusxmSubCategoryModelImpl, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(siriusxmSubCategoryModelImpl.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        siriusxmSubCategoryModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, data);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly.
     */
    @Test
    public void testNotifyEvent_sportsBannerList() throws Exception {
        SiriusxmSubCategoryModelImpl spyModel = Mockito
                .spy(new SiriusxmSubCategoryModelImpl(mSiriusxmSubCategoryPresenter));
        try {
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class
                    .getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(spyModel, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        when(spyModel.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, new ArrayList<>());
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with banner and channel list values.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_withValues() throws Exception {
        SiriusxmSubCategoryModelImpl spyModel = Mockito
                .spy(new SiriusxmSubCategoryModelImpl(mSiriusxmSubCategoryPresenter));
        try {
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class
                    .getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(spyModel, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.FINAL);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        mList.add(channelInfo);
        Field field = siriusxmSubCategoryModelImpl.getClass()
                .getDeclaredField("mBrowseChannelList");
        field.setAccessible(true);
        field.set(spyModel, mList);
        when(spyModel.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, mList);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with null banner list.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_null_bannerList() throws Exception {
        SiriusxmSubCategoryModelImpl spyModel = Mockito
                .spy(new SiriusxmSubCategoryModelImpl(mSiriusxmSubCategoryPresenter));
        try {
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class
                    .getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(spyModel, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.ABANDONED);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        mList.add(channelInfo);
        Field field = siriusxmSubCategoryModelImpl.getClass()
                .getDeclaredField("mBrowseChannelList");
        field.setAccessible(true);
        field.set(spyModel, mList);
        when(spyModel.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, null);
    }

    /**
     * @brief Method to test NotifyEvent for SportsBannerList is invoked properly
     *        with null channel list.
     */
    @Test
    public void testNotifyEvent_sportsBannerList_null_channelList() throws Exception {
        SiriusxmSubCategoryModelImpl spyModel = Mockito
                .spy(new SiriusxmSubCategoryModelImpl(mSiriusxmSubCategoryPresenter));
        try {
            Field stepExprFieldimpl = SiriusxmSubCategoryModelImpl.class
                    .getDeclaredField("mSiriusxmSubCategoryPresenter");
            FieldSetter.setField(spyModel, stepExprFieldimpl, mSiriusxmSubCategoryPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        List<ChannelInfo> mList = new ArrayList<>();
        ChannelInfo channelInfo = new ChannelInfo();
        channelInfo.setChannelNumber(5L);
        channelInfo.setChannelType(SiriusxmConstants.ChannelType.SPORTS);
        channelInfo.setContextualBanner(SiriusxmConstants.SiriusxmGameState.ABANDONED);
        channelInfo.setIsSubscribed(true);
        channelInfo.setIsUpSell(false);
        mList.add(channelInfo);
        Field field = siriusxmSubCategoryModelImpl.getClass()
                .getDeclaredField("mBrowseChannelList");
        field.setAccessible(true);
        field.set(spyModel, null);
        when(spyModel.
                getSiriusxmHmiData()).thenReturn(mSiriusxmHmiData);
        spyModel.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, mList);
    }

    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField= BrowseModelImpl.class.getSuperclass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(siriusxmSubCategoryModelImpl,field);
    }
}
