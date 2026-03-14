/**
 * @file      PersonalAccountPresenterTest.java
 * @brief     Test class for PersonalAccountPresenter class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPersonalAccountModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PersonalAccountPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
/**
 * @brief Class used for testing PersonalAccountPresenter class.
 *
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ScreenResolution.class,PhoneShortcutManager.class})
public class PersonalAccountPresenterTest {
    /**
     * Instance of IPersonalAccountModel class.
     */
    @Mock
    IPersonalAccountModel mPersonalAccountModel;
    /**
     * Instance of PersonalAccountPresenter class.
     */
    @InjectMocks
    PersonalAccountPresenter personalAccountPresenter;

    @Mock
    ScreenResolution screenResolution;

    @Mock
    PhoneShortcutManager phoneShortcutManager;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;
    /**
     * @brief Method invoked initially for calling the constructor.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PhoneShortcutManager.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(PhoneShortcutManager.getInstance()).thenReturn(phoneShortcutManager);
    }

    /**
     * @breif Test method getInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        personalAccountPresenter.getInstance(mContext);
    }

    /**
     * @brief Method to test GetInstance with null.
     */
    @Test
    public void testGetInstanceNull() throws Exception {
        IPersonalAccountPresenter result = PersonalAccountPresenter.getInstance(null);
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Method ti test GetPersonalAccountPhoneData.
     */
    @Test
    public void testGetPersonalAccountPhoneData() throws Exception {
        personalAccountPresenter.getPersonalAccountPhoneData();
    }
    /**
     * @brief Method ti test SetLastViewedTab.
     */
    @Test
    public void testSetLastViewedTab() throws Exception {
        personalAccountPresenter.setLastViewedTab(0);
    }
    /**
     * @brief Method ti test SetLastViewedScreen.
     */
    @Test
    public void testSetLastViewedScreen() throws Exception {
        personalAccountPresenter.setLastViewedScreen(0);
    }
    /**
     * @brief Method ti test GetLastViewedTab.
     */
    @Test
    public void testGetLastViewedTab() throws Exception {
        when(mPersonalAccountModel.getLastViewedTab()).thenReturn(0);

        int result = personalAccountPresenter.getLastViewedTab();
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Method ti test GetLastViewedScreen.
     */
    @Test
    public void testGetLastViewedScreen() throws Exception {
        int result = personalAccountPresenter.getLastViewedScreen();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test updateShortcut.
     */
    @Test
    public void test_updateShortcut() throws Exception {
        personalAccountPresenter.updateShortcut(0, false, null);
    }

    /**
     * @brief Method ti test getPersonalAccountShortcutData.
     */
    @Test
    public void test_getPersonalAccountShortcutData() throws Exception {
        List<FavoriteContactData> favoriteContactData=new ArrayList<>();
        ArrayList result = personalAccountPresenter.getPersonalAccountShortcutData();
        Assert.assertEquals(favoriteContactData, result);
    }

    @Test
    public void test_updateWidgetSize() throws Exception{
        personalAccountPresenter.updateWidgetSize(1,true,"Test");
    }

    @Test
    public void test_readWidgetSizeFromProfile() throws Exception{
        personalAccountPresenter.readWidgetSizeFromProfile(1);
    }

}

