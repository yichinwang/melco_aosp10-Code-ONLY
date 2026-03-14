/**
 * @file       SiriusxmArtistSongNotificationPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmArtistSongNotificationPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;


import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmArtistSongNotificationModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmArtistSongNotificationView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @brief Test for SiriusxmArtistSongNotificationPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmArtistSongNotificationPresenterImpl.class,
        ISiriusxmArtistSongNotificationPresenter.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmArtistSongNotificationPresenterImplTest {

    /**
     * Variable to store SiriusxmArtistSongNotificationPresenterImpl.
     */
    SiriusxmArtistSongNotificationPresenterImpl mSiriusxmArtistSongNotificationPresenter;

    /**
     * Variable to store ISiriusxmArtistSongNotificationView.
     */
    @Mock
    private ISiriusxmArtistSongNotificationView mISiriusxmArtistSongNotificationView;

    /**
     * @brief Method to invoke constructor of SiriusxmRelatedPresenterImpl.
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mISiriusxmArtistSongNotificationView = mock(ISiriusxmArtistSongNotificationView.class);
        mSiriusxmArtistSongNotificationPresenter = new SiriusxmArtistSongNotificationPresenterImpl(mISiriusxmArtistSongNotificationView);
    }

    /**
     * @brief Method to test getArtistAndSongAlerts.
     */
    @Test
    public void test_getArtistAndSongAlerts() {
        mSiriusxmArtistSongNotificationPresenter.getArtistAndSongAlerts();
    }

    /**
     * @brief Method to test removeArtistAndSongAlert.
     */
    @Test
    public void test_removeArtistAndSongAlert() {
        mSiriusxmArtistSongNotificationPresenter.removeArtistAndSongAlert(1);
    }

    /**
     * @brief Method to test enableOrDisableArtistAndSongAlert.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert() {
        mSiriusxmArtistSongNotificationPresenter.enableOrDisableArtistAndSongAlert(1,1);
    }

    /**
     * @brief Method to test getParkingStatus.
     */
    @Test
    public void test_getParkingStatus() {
        mSiriusxmArtistSongNotificationPresenter.getParkingStatus(1);
    }

    /**
     * @brief Method to test setSiriusxmNotificationStatus.
     */
    @Test
    public void test_setSiriusxmNotificationStatus() {
        mSiriusxmArtistSongNotificationPresenter.setSiriusxmNotificationStatus();
    }

}
