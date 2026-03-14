/**
 * @file       PersonalAccountMemorySeatSavePopupPresenterTest.java
 * @brief      test case for PersonalAccountMemorySeatSavePopupPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountMemorySeatSavePopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountMemorySeatSavePopupView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief test class for PersonalAccountMemorySeatSavePopupPresenterTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountMemorySeatSavePopupPresenterTest {

    /**
     * Instance of  PersonalAccountMemorySeatSavePopupPresenter
     */
    @InjectMocks
    private PersonalAccountMemorySeatSavePopupPresenter mMemorySeatSavePopupPresenter;

    /**
     * Instance of  IPersonalAccountMemorySeatSavePopupView
     */
    @Mock
    private IPersonalAccountMemorySeatSavePopupView mPersonalAccountMemorySeatSavePopupView;

    /**
     * @brief Method to test saveMemorySeatAccount
     * @throws Exception
     */
    @Test
    public void test_saveMemorySeatAccount() throws Exception {
        Field field = mMemorySeatSavePopupPresenter.getClass()
                .getDeclaredField("mProfileMemorySeatSavePopupView");
        field.setAccessible(true);
        field.set(mMemorySeatSavePopupPresenter, mPersonalAccountMemorySeatSavePopupView);
        mMemorySeatSavePopupPresenter.saveMemorySeatAccount(1,1);
    }

    /**
     *  @brief Method to test playBonkTone
     */
    @Test
    public void test_playBonkTone(){
        mMemorySeatSavePopupPresenter.playBonkTone();
    }

    /**
     *  @brief Method to test test_nullifyInstance
     * @throws Exception
     */
    @Test
    public void test_nullifyInstance() {
        mMemorySeatSavePopupPresenter.nullifyInstance();
    }
}
