/**
 * @file        RadioSettingsPresenterImplTest.java
 * @brief       This file contains the test implementation
 *              of the RadioSettingsPresenterImplTest class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.RadioSettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.RadioSettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IRadioSettingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioSettingsView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;

import org.junit.Assert;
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
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Implementation for RadioSettingsPresenterImplTest class.
 *        It contains the test implementation of the RadioSettingsPresenterImpl tests.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, RadioSettingsPresenterImpl.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioSettingsPresenterImplTest {

    /**
     * Variable to Store the RadioSettingsPresenterImpl object
     */
    @Mock
    private RadioSettingsPresenterImpl mInstance;

    /**
     * Variable to Store the IRadioSettingsView object
     */
    @Mock
    IRadioSettingsView mSettingPresenter;

    @Mock
    RadioSettingsModelImpl mSettingsModel;


    @Mock
    RadioHmiData mRadioHmiData;

    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;


    /**
     * @brief Method to invoke constructor of RadioSettingsPresenterImpl
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mInstance= new RadioSettingsPresenterImpl(mSettingPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);

        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);


    }

    /**
     * @brief Method to check the getAnnouncementType.
     */
    @Test
    public void getAnnouncementTypeTest () {
        mInstance.getAnnouncementType();
        Mockito.verifyNoMoreInteractions(mSettingsModel);
    }

    /**
     * @brief Method to check the getAfStatus.
     */
    @Test
    public void getAfStatusTest () {
        mInstance.getAfStatus();
        Mockito.verifyNoMoreInteractions(mSettingsModel);
    }

    /**
     * @brief Method to check the setAfType.
     */
    @Test
    public void setAfType () {
        mInstance.setAfType(0);
        Mockito.verifyNoMoreInteractions(mSettingsModel);
    }

    /**
     * @brief Method to check the setServiceFollowing.
     */
    @Test
    public void setServiceFollowingType () {
        mInstance.setServiceFollowingType(0);
        Mockito.verifyNoMoreInteractions(mSettingsModel);
    }

    /**
     * @brief Method to check the getServiceFollowing.
     */
    @Test
    public void getsetAnnouncementUpdateOnDisable() {
        List<AnnouncementSettingInfo>
                announcementSettingInfoList = new ArrayList<>();
        mSettingsModel.setAnnouncementType(announcementSettingInfoList);
        verify(mSettingsModel,times(1)).
                setAnnouncementType(announcementSettingInfoList);
    }

    /**
     * @brief Method to check the setTaStatus.
     */
    @Test
    public void test_setTaStatus() {
        mSettingsModel.setTaStatus(false);
        verify(mSettingsModel,times(1)).
                setTaStatus(false);
    }

    /**
     * @brief Method to check the getServiceFollowing.
     */
    @Test
    public void getServiceFollowingTest () {
        mInstance.getServiceFollowing();
        Mockito.verifyNoMoreInteractions(mSettingsModel);
    }

    /**
     * @brief Method to check the setAnnouncementType.
     */
    @Test
    public void setAnnouncementTypeTest () {
        List<AnnouncementSettingInfo> announcementSettingInfoList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            announcementSettingInfo.setType(2000);
        }
        mInstance.setAnnouncementType(announcementSettingInfoList);
        Mockito.verifyNoMoreInteractions(mSettingsModel);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mInstance.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }



}