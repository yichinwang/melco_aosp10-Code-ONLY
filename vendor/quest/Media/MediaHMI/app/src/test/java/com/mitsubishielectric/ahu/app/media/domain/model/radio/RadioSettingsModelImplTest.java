/**
 * @file        RadioSettingsModelImplTest.java
 * @brief       This file contains the test implementation
 *              of the RadioSettingsModelImplTest class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;


import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.RadioSettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabBrowseEnsembleListModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IRadioSettingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.RadioSettingsPresenterImpl;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Implementation for RadioSettingsModelImplTest class.
 *        It contains the test implementation of the RadioSettingsModelImpl tests.
 */


@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,ServiceInterfaceManager.class})

public class RadioSettingsModelImplTest {

    /**
     * Variable to Store the RadioSettingsModelImpl object
     */
    private RadioSettingsModelImpl mInstance;

    /**
     * Variable to Store the IRadioSettingPresenter object
     */
    IRadioSettingPresenter mSettingView;

    @Mock
    RadioHmiData mRadioHmiData;

    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * @brief Method to invoke constructor of RadioSettingsPresenterImpl
     */
    @Before
    public void setUp() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);

        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);

        mInstance=new RadioSettingsModelImpl(mSettingView);
    }

    /**
     * @brief Method to check the getAnnouncementType.
     */
    @Test
    public void getAnnouncementTypeTest () {
        List<AnnouncementSettingInfo> announcementInfos = mInstance.getAnnouncementType();
        Assert.assertNotNull(announcementInfos);
    }

    /**
     * @brief Method to check the setAfType.
     */
    @Test
    public void setAfTypeTest () {
      when(mInstance.setAfType(0)).thenReturn(0);
        int result = mInstance.setAfType(0);
        Assert.assertEquals(0, result);

    }

    /**
     * @brief Method to check the setServiceFollowingType.
     */
    @Test
    public void setServiceFollowingTypeTest () {
        int result = mInstance.setServiceFollowingType(0);
        Assert.assertEquals(0, result);

    }

    /**
     * @brief Method to check the getServiceFollowing.
     */
    @Test
    public void getServiceFollowingTest () {
        int result = mInstance.getServiceFollowing();
        Assert.assertEquals(0, result);

    }

    /**
     * @brief Method to check the getAfStatus.
     */
    @Test
    public void getAfStatusTest () {
        int result = mInstance.getAfStatus();
        Assert.assertEquals(0, result);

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
        int result = mInstance.setAnnouncementType(announcementSettingInfoList);
        Assert.assertEquals(0, result);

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