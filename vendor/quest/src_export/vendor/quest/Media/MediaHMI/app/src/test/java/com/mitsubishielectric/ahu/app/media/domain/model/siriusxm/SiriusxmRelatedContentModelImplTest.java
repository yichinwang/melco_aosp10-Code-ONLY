/**
 * @file       SiriusxmRelatedContentModelImplTest.java
 * @brief      This file contains test implementation of SiriusxmRelatedContentModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmRelatedContentPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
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
 * @brief Test for  SiriusxmRelatedContentModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, SiriusxmHmiData.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmRelatedContentModelImplTest {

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
     * Variable to store mock object of SiriusxmRelatedContentModelImpl.
     */
    @InjectMocks
    SiriusxmRelatedContentModelImpl mSiriusxmRelatedContentModelImpl;

    /**
     * variable to store mock object of ISiriusxmMetadataPresenter.
     */
    @Mock
    ISiriusxmRelatedContentPresenter mISiriusxmRelatedContentPresenter;

    /**
     * Variable to store object of RadiomHmiData.
     */
    @Mock
    RadioHmiData mRadiomHmiData;
    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn
                (mSiriusxmHmiData);
    }

    /**
     * @brief Method to test getRelatedChannelList() returns success.
     */
    @Test
    public void test_getRelated_ForSuccess() {
        when(mSiriusxmRelatedContentModelImpl.getRelatedChannelList()).thenReturn
                (SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmRelatedContentModelImpl
                .getRelatedChannelList());
    }

    /**
     * @brief Method to test getRelatedChannelList() returns fail.
     */
    @Test
    public void test_getRelatedChannelList_ForFailure() {
        when(mSiriusxmRelatedContentModelImpl.getRelatedChannelList()).thenReturn
                (SiriusxmConstants.ApiResult.RESULT_FAIL);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_FAIL, mSiriusxmRelatedContentModelImpl
                .getRelatedChannelList());
    }

    /**
     * @brief Method to test the tuneChannel returns success.
     */
    @Test
    public void test_tuneChannel_ForSuccess() {
        SiriusxmRelatedContentModelImpl spyModel = Mockito.spy(new SiriusxmRelatedContentModelImpl(
                mISiriusxmRelatedContentPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(mSiriusxmRelatedContentModelImpl.tuneChannel(121)).thenReturn(SiriusxmConstants
                .ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmRelatedContentModelImpl
                .tuneChannel(121));
    }

    /**
     * @brief Method to test getKeySenseValue.
     */
    @Test
    public void test_getKeySenseValue() throws Exception {
       mSiriusxmRelatedContentModelImpl.getKeySenseValue();
    }

    /**
     * @brief Method to test the tuneChannel returns fail.
     */
    @Test
    public void test_tuneChannel_ForFailure() {
        SiriusxmRelatedContentModelImpl spyModel = Mockito.spy(new SiriusxmRelatedContentModelImpl(
                mISiriusxmRelatedContentPresenter));
        RadioHmiData radioHmiData = Mockito.spy(new RadioHmiData());
        when(spyModel.getRadioHmiData()).thenReturn(radioHmiData);
        RadioHmiServiceInterface spyInterafce = Mockito.spy(new RadioHmiServiceInterface(radioHmiData));
        when(spyModel.getRadioHmiServiceInterface()).thenReturn(spyInterafce);
        when(mSiriusxmRelatedContentModelImpl.tuneChannel(121)).thenReturn(SiriusxmConstants
                .ApiResult.RESULT_FAIL);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_FAIL, mSiriusxmRelatedContentModelImpl
                .tuneChannel(121));
    }

    /**
     * @brief Method to test getSignalState.
     */
    @Test
    public void test_getSignalState() throws Exception {
        mSiriusxmRelatedContentModelImpl.getSignalState();
    }

    /**
     * @brief Method to test getCurrentChannelInfo.
     */
    @Test
    public void test_getCurrentChannelInfo() throws Exception {
        mSiriusxmRelatedContentModelImpl.getCurrentChannelInfo();
    }

    /**
     * @brief Method to test getSubscribeModal.
     */
    @Test
    public void test_getSubscribeModal() throws Exception {
        mSiriusxmRelatedContentModelImpl.getSubscribeModal();
    }

    /**
     * @brief Method to test getUpSellModal.
     */
    @Test
    public void test_getUpSellModal() throws Exception {
        mSiriusxmRelatedContentModelImpl.getUpSellModal();
    }

    /**
     * @brief Method to test getChannelNumberInHmiData.
     */
    @Test
    public void test_getChannelNumberInHmiData() throws Exception {
        mSiriusxmRelatedContentModelImpl.getChannelNumberInHmiData();
    }

}