/**
 * @file        SiriusxmSettingsModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmSettingsModelImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abdul Azeez H
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISiriusxmSettingsPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SiriusxmSettingsPresenterImpl;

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

/**
 * @brief Test for SiriusxmSettingsPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmSettingsModelImpl.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmSettingsModelImplTest {
    /**
     * Variable to store mock object of SiriusxmSettingsPresenterImpl
     */
    @InjectMocks
    SiriusxmSettingsModelImpl mSiriusxmSettingsModelImpl;

    /**
     * Variable to store object of ISiriusxmSettingsPresenter
     */
    @Mock
    ISiriusxmSettingsPresenter mSiriusxmSettingsPresenter;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getAvailableSiriusxmSettingsListCategory().
     */
    @Test
    public void test_getAvailableSiriusxmSettingsListCategory() {
        mSiriusxmSettingsModelImpl.getAvailableSiriusxmSettingsListCategory();
    }

}
