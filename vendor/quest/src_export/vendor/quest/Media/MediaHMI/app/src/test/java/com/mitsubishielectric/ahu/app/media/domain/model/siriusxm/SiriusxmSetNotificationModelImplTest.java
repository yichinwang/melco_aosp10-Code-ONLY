/**
 * @file SiriusxmSetNotificationModelImplTest.java
 * @brief This file contains test implementation of SiriusxmSetNotificationModelImplTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anisha
 */
package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.BuildConfig;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SiriusxmSettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSetNotificationPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.apache.tools.ant.taskdefs.Length;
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
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmSetNotificationModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@Config(constants = BuildConfig.class)
@PrepareForTest({SiriusxmSetNotificationModelImpl.class, ServiceInterfaceManager.class,
        LogUtility.class, SiriusxmHmiServiceInterface.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmSetNotificationModelImplTest {

    /**
     * Variable to store mock object of ISiriusxmSetNotificationPresenter.
     */
    @Mock
    private ISiriusxmSetNotificationPresenter siriusxmSetNotificationPresenter;

    /**
     * Variable to store mock object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store  object of SiriusxmSetNotificationModelImpl.
     */
    @InjectMocks
    private SiriusxmSetNotificationModelImpl spyModel;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    private SiriusxmHmiServiceInterface spyInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    private ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store mock object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(SiriusxmHmiServiceInterface.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        spyModel = Mockito
                .spy(new SiriusxmSetNotificationModelImpl(siriusxmSetNotificationPresenter));
        spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(mSiriusxmHmiData));
    }

    /**
     * @brief Method to test addArtistAlert().
     */
    @Test
    public void test_addArtistAlert() {
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface())
                .thenReturn(spyInterface);
        spyModel.addArtistAlert(1);
    }

    /**
     * @brief Method to test addSongAlert().
     */
    @Test
    public void test_addSongAlert() {
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface())
                .thenReturn(spyInterface);
        spyModel.addSongAlert(1);
    }

    /**
     * @brief Method to test getCurrentArtistSongAlertCount().
     */
    @Test
    public void test_getCurrentArtistSongAlertCount() {
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface())
                .thenReturn(spyInterface);
        spyModel.getCurrentArtistSongAlertCount();
    }

    /**
     * @brief Method to test addSportsTeamAlert().
     */
    @Test
    public void test_addSportsTeamAlert() {
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface())
                .thenReturn(spyInterface);
        spyModel.addSportsTeamAlert(1, 1);
    }

    /**
     * @brief Method to test removeSportsTeamAlert().
     */
    @Test
    public void test_removeSportsTeamAlert() {
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface())
                .thenReturn(spyInterface);
        spyModel.removeSportsTeamAlert(1, 1);
    }

}