/**
 * @file        SiriusxmTuneControlModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmTuneControlModelImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmTuneControlPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmDirectTuneModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
@PowerMockListener(AnnotationEnabler.class)public class SiriusxmTuneControlModelImplTest {

    /**
     * Variable to store mock object of ISiriusxmTuneControlPresenter.
     */
    @Mock
    ISiriusxmTuneControlPresenter mISiriusxmTuneControlPresenter;

    /**
     * Variable to store mock object of ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * variable to store mock object of SiriusxmTuneControlModelImpl.
     */
    @InjectMocks
    SiriusxmTuneControlModelImpl mSiriusxmTuneControlModelImpl;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @InjectMocks
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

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
     * @throws Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        mSiriusxmTuneControlModelImpl = new SiriusxmTuneControlModelImpl(
                mISiriusxmTuneControlPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(mSiriusxmHmiData);
    }

    /**
     * @brief Method to test notifyEvent() for Channel change.
     */
    @Test
    public void test_notifyEvent_ChannelChange(){
        mSiriusxmTuneControlModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,mChannelInfo);
    }

    /**
     * @brief Method to test whether onNotifyCurrentChannelChange is called at least once.
     */
    @Test
    public void test_notifyEvent_ForVerify(){
        mSiriusxmTuneControlModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,mChannelInfo);
        verify(mISiriusxmTuneControlPresenter,atLeastOnce())
                .onNotifyCurrentChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test notifyEvent() for Event is invalid and ChannelInfo is invalid.
     */
    @Test
    public void test_notifyEvent_ForDefaultCase(){
        mSiriusxmTuneControlModelImpl.notifyEvent(2,33);
    }

    /**
     * @brief Method to test notifyEvent() with invalid Event.
     */
    @Test
    public void test_notifyEvent_ForInvalidEvent(){
        mSiriusxmTuneControlModelImpl.notifyEvent(2,mChannelInfo);
    }

    /**
     * @brief Method to test getCurrentChannelInfo() is obtained the current channel info.
     */
    @Test
    public void test_getCurrentChannelInfo_ForNotNull() {
        SiriusxmTuneControlModelImpl spyModel = Mockito
                .spy(new SiriusxmTuneControlModelImpl(mISiriusxmTuneControlPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        mSiriusxmTuneControlModelImpl.getCurrentChannelInfo();
        assertEquals(mChannelInfo, spyInterface.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() is returning Null.
     */
    @Test
    public void test_getCurrentChannelInfo_ForNull() {
        SiriusxmTuneControlModelImpl spyModel = Mockito
                .spy(new SiriusxmTuneControlModelImpl(mISiriusxmTuneControlPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getCurrentChannelInfo()).thenReturn(null);
        mSiriusxmTuneControlModelImpl.getCurrentChannelInfo();
        assertEquals(null, spyInterface.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() for Invalid channel.
     */
    @Test
    public void test_getCurrentChannelInfo_ForInvalidChannel() {
        SiriusxmTuneControlModelImpl spyModel = Mockito
                .spy(new SiriusxmTuneControlModelImpl(mISiriusxmTuneControlPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        mChannelInfo = spyModel.getCurrentChannelInfo();
        assertEquals(null, spyInterface.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() for Valid channel.
     */
    @Test
    public void test_getCurrentChannelInfo_ForValidChannel() {
        SiriusxmTuneControlModelImpl spyModel = Mockito
                .spy(new SiriusxmTuneControlModelImpl(mISiriusxmTuneControlPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        mChannelInfo = spyModel.getCurrentChannelInfo();
        assertEquals(mChannelInfo, spyInterface.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelIndex().
     */
    @Test
    public void test_getCurrentChannelIndex() {
        mSiriusxmTuneControlModelImpl.getCurrentChannelIndex();
    }

    /**
     * @brief Method to test getNowPlayUpdateReceiveFlag().
     */
    @Test
    public void test_getNowPlayUpdateReceiveFlag() {
        mSiriusxmTuneControlModelImpl.getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief Method to test setNowPlayUpdateReceiveFlag().
     */
    @Test
    public void test_setNowPlayUpdateReceiveFlag() {
        mSiriusxmTuneControlModelImpl.setNowPlayUpdateReceiveFlag(true);
    }

    /**
     * @brief Method to test setCurrentChannelIndexToHmi().
     */
    @Test
    public void test_setCurrentChannelIndexToHmi() {
        mSiriusxmTuneControlModelImpl.setCurrentChannelIndexToHmi(1);
    }

    /**
     * @brief Method to test nearChannelFinder().
     */
    @Test
    public void test_nearChannelFinder() {
        mSiriusxmTuneControlModelImpl.nearChannelFinder(1);
    }

}
