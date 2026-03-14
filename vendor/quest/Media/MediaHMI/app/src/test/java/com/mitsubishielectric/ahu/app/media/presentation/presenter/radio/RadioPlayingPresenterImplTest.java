/**
 * @file       RadioPlayingPresenterImplTest.java
 * @brief      This file contains test implementation of RadioPlayingPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlayingView;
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
 * @brief Test for RadioPlayingPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
//@PowerMockRunnerDelegate(RobolectricTestRunner.class)
//@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})
//@PowerMockListener(AnnotationEnabler.class)

public class RadioPlayingPresenterImplTest {

    /**
     * Variable to store object of RadioPlayingPresenterImpl.
     */
    RadioPlayingPresenterImpl mRadioPlayingPresenterImpl;

    /**
     * Variable to store mock object of IRadioPlayingView.
     */
    @Mock
    IRadioPlayingView mIRadioPlayingView;

    /**
     * @brief Method to invoke constructor of RadioPlayingPresenterImpl.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_setup() throws Exception {
        mRadioPlayingPresenterImpl = new RadioPlayingPresenterImpl(mIRadioPlayingView);
    }
}