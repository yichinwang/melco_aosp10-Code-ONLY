/**
 * @file        RadioBrowseSelectorPresenterImpl.java
 * @brief       This file contains the test implementations for MixedPresetModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vivek Mampilly
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioBrowseSelectorModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseSelectorView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * @brief Test for RadioBrowseSelectorPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioBrowseSelectorPresenterImplTest {

    /**
     * Variable to store mock object of IRadioBrowseSelectorView.
     */
    @Mock
    IRadioBrowseSelectorView mRadioBrowseSelectorView;

    /**
     * Variable to store mock object of IRadioBrowseSelectorModel.
     */
    @Mock
    IRadioBrowseSelectorModel mRadioBrowseSelectorModel;

    /**
     * Variable to store mock object of IMediaBaseView.
     */
    @Mock
    IMediaBaseView mMediaBaseView;

    /**
     * Variable to store mock object of IMediaBaseModel.
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store mock object of IRadioBrowseSelectorView.
     */
    @Mock
    IRadioBrowseSelectorView mIRadioBrowseSelectorView;

    /**
     * Variable to store mock object of RadioBrowseSelectorPresenterImpl.
     */
    RadioBrowseSelectorPresenterImpl radioBrowseSelectorPresenterImpl;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        radioBrowseSelectorPresenterImpl = new RadioBrowseSelectorPresenterImpl(mIRadioBrowseSelectorView);
    }

    /**
     * Method to be called before a test case.
     *
     * @throws Exception: Exception.
     */

    @Test
    public void test_initBasePresenter() throws Exception {
        radioBrowseSelectorPresenterImpl.start();
    }

}