/**
 * @file       PersonalAccountAvatarCategoryModelTest.java
 * @brief      test case for PersonalAccountAvatarCategoryModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     AshwiniSuresh k
 */
package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief test case for PersonalAccountAvatarCategoryModel.class
 */
@RunWith(PowerMockRunner.class)
public class PersonalAccountAvatarCategoryModelTest {
    /**
     * instance of PersonalAccountAvatarCategoryModel
     */
    @InjectMocks
    private PersonalAccountAvatarCategoryModel mPersonalAccountAvatarCategoryModel;

    /**
     * instance of PersonalAccountServiceInterfaceManager
     */
    @Mock
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager;

    /**
     * @brief method to test getAvailableAvatarCategory
     */
    @Test
    public void getAvailableAvatarCategory() {
        mPersonalAccountAvatarCategoryModel.getAvailableAvatarCategory(true, 1);
    }
}
