/**
 * @file       RadioPlayingModelImplTest.java
 * @brief      This file contains test implementation of RadioPlayingModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlayingPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * @brief Test for RadioPlayingModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioPlayingModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})

public class RadioPlayingModelImplTest {

    /**
     * Variable to store object of RadioPlayingModelImpl.
     */
    RadioPlayingModelImpl mRadioPlayingModelImpl;

    /**
     * Variable to store mock object of IRadioPlayingPresenter.
     */
    @Mock
    IRadioPlayingPresenter mRadioPlayingPresenter;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_setup() throws Exception {
        mRadioPlayingModelImpl = new RadioPlayingModelImpl(mRadioPlayingPresenter);
    }
}