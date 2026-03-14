/**
 * * @file       PersonalAccountChangeMemorySeatPresenterTest.java
 *  * @brief      test case for PersonalAccountChangeMemorySeatPresenter.class
 *  * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *  *             ALL RIGHTS RESERVED
 *  * @author     Ashwinisuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountChangeMemorySeatModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief test class for PersonalAccountChangeMemorySeatPresenterTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountChangeMemorySeatPresenterTest {

    /**
     * Instance of PersonalAccountChangeMemorySeatPresenter
     */
    @InjectMocks
    private PersonalAccountChangeMemorySeatPresenter mPersonalAccountChangeMemorySeatPresenter;

    /**
     * @brief Method to test PersonalAccountChangeMemorySeatPresenter
     * @throws Exception
     */
    @Test
    public void test_PersonalAccountChangeMemorySeatPresenter() {
    }

    /**
     *  @brief Method to test saveMemorySeatAccount
     */
    @Test
    public void test_saveMemorySeatAccount() {
        mPersonalAccountChangeMemorySeatPresenter.saveMemorySeatAccount(1, 1);
    }

    /**
     *  @brief Method to test playBonkTone
     */
    @Test
    public void test_playBonkTone() {
        mPersonalAccountChangeMemorySeatPresenter.playBonkTone();
    }

    /**
     *  @brief Method to test nullifyInstance
     */
    @Test
    public void test_nullifyInstance() {
        mPersonalAccountChangeMemorySeatPresenter.nullifyInstance();
    }
}
