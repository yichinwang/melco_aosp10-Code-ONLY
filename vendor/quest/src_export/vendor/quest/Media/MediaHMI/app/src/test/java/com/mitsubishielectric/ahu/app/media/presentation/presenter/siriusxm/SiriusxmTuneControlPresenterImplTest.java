/**
 * @file        SiriusxmTuneControlPresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmTuneControlPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmTuneControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmTuneControlView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//import com.mitsubishielectric.ahu.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief Test for SiriusxmTuneControlPresenterImpl class.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class SiriusxmTuneControlPresenterImplTest {

    /**
     * Variable to store mock object of SiriusxmTuneControlPresenterImpl.
     */
    @InjectMocks
    SiriusxmTuneControlPresenterImpl mSiriusxmTuneControlPresenterImpl;

    /**
     * Variable to store mock object of SiriusxmTuneControlModelImpl
     */
    @Mock
    SiriusxmTuneControlModelImpl mSiriusxmTuneControlModelImpl;

    /**
     * Variable to store object of IsirusxmTuneControlView.
     */
    @Mock
    ISiriusxmTuneControlView mISiriusxmTuneControlView;

    /**import com.mitsubishielectric.ahu.lib.mediacommoninterface.BalanceFadeValues;

     * Variable to store object of ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test the getCurrentChannelInfo() for null.
     */
    @Test
    public void test_getCurrentChannelInfo_ForNull() {
        when(mSiriusxmTuneControlModelImpl.getCurrentChannelInfo()).thenReturn(null);
        assertEquals(null, mSiriusxmTuneControlPresenterImpl.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test the getCurrentChannelInfo() for not null.
     */
    @Test
    public void test_getCurrentChannelInfo_ForNotNull() {
        when(mSiriusxmTuneControlModelImpl.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        assertEquals(mChannelInfo, mSiriusxmTuneControlPresenterImpl.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test the getCurrentChannelInfo() is called at least once.
     */
    @Test
    public void test_getCurrentChannelInfo_ForVerify(){
        mSiriusxmTuneControlPresenterImpl.getCurrentChannelInfo();
        verify(mSiriusxmTuneControlModelImpl,atLeastOnce()).getCurrentChannelInfo();
    }

    /**
     * @brief Method to test the onNotifyCurrentChannelChange() is called at least once.
     */
    @Test
    public void test_onNotifyCurrentChannelChange_ForVerify(){
        mSiriusxmTuneControlPresenterImpl.onNotifyCurrentChannelChange(mChannelInfo);
        verify(mISiriusxmTuneControlView,atLeastOnce()).onNotifyCurrentChannelChange(mChannelInfo);
    }

    /**
    * @brief Method to test the onNotifyCurrentChannelChange() for Null values.
    */
    @Test
    public void test_onNotifyCurrentChannelChange_ForNull(){
        mSiriusxmTuneControlPresenterImpl.onNotifyCurrentChannelChange(null);
        verify(mISiriusxmTuneControlView,atLeastOnce()).onNotifyCurrentChannelChange(null);
    }

    /**
     * @brief Method to test onNotifyCurrentChannelChange() for Not null values
     */
    @Test
    public void test_onNotifyCurrentChannelChange_ForNotNull(){
        mSiriusxmTuneControlPresenterImpl.onNotifyCurrentChannelChange(mChannelInfo);
        verify(mISiriusxmTuneControlView,atLeastOnce()).onNotifyCurrentChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test sxmScreenNavigationEvent()
     */
    @Test
    public void test_sxmScreenNavigationEvent(){
        String screen = "sxmScreenNavigationEvent";
        mSiriusxmTuneControlPresenterImpl.sxmScreenNavigationEvent(screen);
    }


    /**
     * @brief Method to test getCurrentUpdatedChannelIndex()
     */
    @Test
    public void test_getCurrentUpdatedChannelIndex(){
        mSiriusxmTuneControlPresenterImpl.getCurrentUpdatedChannelIndex();
    }

    /**
     * @brief Method to test getNowPlayUpdateReceiveFlag()
     */
    @Test
    public void test_getNowPlayUpdateReceiveFlag(){
        mSiriusxmTuneControlPresenterImpl.getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief Method to test setCurrentChannelIndexToHmi()
     */
    @Test
    public void test_setCurrentChannelIndexToHmi(){
        mSiriusxmTuneControlPresenterImpl.setCurrentChannelIndexToHmi(1);
    }

    /**
     * @brief Method to test nearChannelFinder()
     */
    @Test
    public void test_nearChannelFinder(){
        mSiriusxmTuneControlPresenterImpl.nearChannelFinder(1);
    }

}
