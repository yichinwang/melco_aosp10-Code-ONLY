/**
 * @file       SiriusxmArtistSongNotificationModelImpl.java
 * @brief      This file contains test implementation of SiriusxmArtistSongNotificationModelImpl class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmArtistSongNotificationPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test for SiriusxmArtistSongNotificationModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmArtistSongNotificationModelImplTest {
    /**
     * Variable to store
     */
    @Mock
    ISiriusxmArtistSongNotificationPresenter mArtistSongNotificationPresenter;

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
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store object of ArtistSongAlertInfo list.
     */
    @Mock
    List<ArtistSongAlertInfo> mArtistSongAlertInfoList;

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
    }

    /**
     * @brief Method to test getArtistAndSongAlerts for verify.
     */
    @Test
    public void test_getArtistAndSongAlerts_ForVerify() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new SiriusxmArtistSongNotificationModelImpl(
                mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getArtistAndSongAlerts();
        verify(spyInterafce, times(1)).getArtistAndSongAlerts();
    }


    /**
     * @brief Method to test getArtistAndSongAlerts for valid.
     */
    @Test
    public void test_getArtistAndSongAlerts_ForValid() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new SiriusxmArtistSongNotificationModelImpl(
                mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getArtistAndSongAlerts()).thenReturn(mArtistSongAlertInfoList);
        assertEquals(mArtistSongAlertInfoList, spyInterafce.getArtistAndSongAlerts());
    }

    /**
     * @brief Method to test getArtistAndSongAlerts for null.
     */
    @Test
    public void test_getArtistAndSongAlerts_ForNull() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new SiriusxmArtistSongNotificationModelImpl(
                mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.getArtistAndSongAlerts()).thenReturn(null);
        assertEquals(null, spyInterafce.getArtistAndSongAlerts());
    }

    /**
     * @brief Method to test removeArtistAndSongAlert for verify.
     */
    @Test
    public void test_removeArtistAndSongAlert_ForVerify() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new SiriusxmArtistSongNotificationModelImpl(
                mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.removeArtistAndSongAlert(10);
        verify(spyInterafce, times(1)).removeArtistAndSongAlert(10);
    }

    /**
     * @brief Method to test getArtistAndSongAlerts for failure.
     */
    @Test
    public void test_removeArtistAndSongAlert_ForValid() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new
                SiriusxmArtistSongNotificationModelImpl(mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface
                (siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.removeArtistAndSongAlert(10)).thenReturn(SiriusxmConstants.TunerResult
                .RESULT_FAIL);
        assertEquals(SiriusxmConstants.TunerResult.RESULT_FAIL, spyInterafce
                .removeArtistAndSongAlert(10));
    }

    /**
     * @brief Method to test getArtistAndSongAlerts for failure.
     */
    @Test
    public void test_removeArtistAndSongAlert_ForSuccess() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new
                SiriusxmArtistSongNotificationModelImpl(mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface
                (siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.removeArtistAndSongAlert(10)).thenReturn(SiriusxmConstants.TunerResult
                .RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.TunerResult.RESULT_SUCCESS, spyInterafce
                .removeArtistAndSongAlert(10));
    }

    /**
     * @brief Method to test removeArtistAndSongAlert for verify.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert_ForVerify() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new
                SiriusxmArtistSongNotificationModelImpl(mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface
                (siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications.ENABLE, 10);
        verify(spyInterafce, times(1)).enableOrDisableArtistAndSongAlert(SiriusxmConstants
                .AlertNotifications.ENABLE, 10);
    }

    /**
     * @brief Method to test getArtistAndSongAlerts for failure.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert_ForSuccess() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new
                SiriusxmArtistSongNotificationModelImpl(mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface
                (siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications
                .ENABLE, 10)).thenReturn(SiriusxmConstants.TunerResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.TunerResult.RESULT_SUCCESS, spyInterafce
                .enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications.ENABLE,
                        10));
    }

    /**
     * @brief Method to test getArtistAndSongAlerts for failure.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert_ForFailure() {
        SiriusxmArtistSongNotificationModelImpl spyModel = Mockito.spy(new
                SiriusxmArtistSongNotificationModelImpl(mArtistSongNotificationPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface
                (siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyModel.enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications
                .ENABLE, 10)).thenReturn(SiriusxmConstants.TunerResult.RESULT_FAIL);
        assertEquals(SiriusxmConstants.TunerResult.RESULT_FAIL, spyInterafce
                .enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications.ENABLE,
                        10));
    }
}
