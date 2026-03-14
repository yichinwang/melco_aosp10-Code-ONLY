/**
 * @file       SiriusxmSetNotificationPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmSetNotificationModelImplTest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Anisha
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.BuildConfig;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmSetNotificationModel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmSetNotificationPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
public class SiriusxmSetNotificationPresenterImplTest {

    /**
     * Variable to store the mock object of SiriusxmSetNotificationPresenterImpl.
     */
    @InjectMocks
    private SiriusxmSetNotificationPresenterImpl mSiriusxmSetNotificationPresenterImpl;

    /**
     * Variable to store the mock object of ISiriusxmSetNotificationModel.
     */
    @Mock
    ISiriusxmSetNotificationModel mSiriusxmSetNotificationModel;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test addSongAlert().
     */
    @Test
    public void addSongAlert()  throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        mSiriusxmSetNotificationPresenterImpl.addSongAlert(1);
        verify(mSiriusxmSetNotificationModel, atLeast(1)).addSongAlert(1);
    }

    /**
     * @brief Method to test addArtistAlert().
     */
    @Test
    public void addArtistAlert() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        mSiriusxmSetNotificationPresenterImpl.addArtistAlert(1);
        verify(mSiriusxmSetNotificationModel, atLeast(1)).addArtistAlert(1);
    }

    /**
     * @brief Method to test getCurrentArtistSongAlertCount() for succcess.
     */
    @Test
    public void test_getCurrentArtistSongAlertCount_ForSuccess() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        when(mSiriusxmSetNotificationPresenterImpl.getCurrentArtistSongAlertCount()).thenReturn(1);
        assertEquals(1, mSiriusxmSetNotificationPresenterImpl.getCurrentArtistSongAlertCount());
    }

    /**
     * @brief Method to test addSportsTeamAlert() with valid number.
     */
    @Test
    public void test_addSportsTeamAlert() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        mSiriusxmSetNotificationPresenterImpl.addSportsTeamAlert(1 , 1);
        verify(mSiriusxmSetNotificationModel, atLeast(1)).addSportsTeamAlert(1 , 1);
    }

    /**
     * @brief Method to test addSportsTeamAlert() with invalid number.
     */
    @Test
    public void test_addSportsTeamAlertInvalidNum() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        mSiriusxmSetNotificationPresenterImpl.addSportsTeamAlert(-1 , -1);
        verify(mSiriusxmSetNotificationModel, atLeast(1)).addSportsTeamAlert(-1 , -1);
    }

    /**
     * @brief Method to test removeSportsTeamAlert() with valid number.
     */
    @Test
    public void test_removeSportsTeamAlert() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        mSiriusxmSetNotificationPresenterImpl.removeSportsTeamAlert(1 , 1);
        verify(mSiriusxmSetNotificationModel, atLeast(1)).removeSportsTeamAlert(1 , 1);
    }

    /**
     * @brief Method to test removeSportsTeamAlert() with invalid number.
     */
    @Test
    public void test_removeSportsTeamAlertInvalidNum() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSiriusxmSetNotificationModel").set(mSiriusxmSetNotificationPresenterImpl, mSiriusxmSetNotificationModel);
        mSiriusxmSetNotificationPresenterImpl.removeSportsTeamAlert(-1 , -1);
        verify(mSiriusxmSetNotificationModel, atLeast(1)).removeSportsTeamAlert(-1 , -1);
    }

    /**
     * @brief   Method for reflection of private variable.
     * @param   declarable name of the declared variable
     * @return  object of the reflection field
     * @throws  NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mSiriusxmSetNotificationPresenterImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}