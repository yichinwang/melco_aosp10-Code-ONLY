/**
 * @file         RadioBrowsePresenterImpTest.java
 * @brief        This file contains test implementation of RadioBrowsePresenterImpTest class
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

/**
 * @brief Test for RadioBrowsePresenterImp class.
 */
@RunWith(PowerMockRunner.class)
//@PowerMockRunnerDelegate(RobolectricTestRunner.class)
//@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})

@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioHmiServiceInterface.class,
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioBrowsePresenterImpTest {

    /**
     * Variable to store mock PowerMockRule.
     */
//    @Rule
//    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * Variable store mock object of SourceStateInfo.
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of RadioBrowsePresenterImpTest.
     */
    @InjectMocks
    private RadioBrowsePresenterImp mRadioBrowsePresenterImp;

    /**
     * Variable store mock object of IRadioBrowseView.
     */
    @Mock
    private IRadioBrowseView mIradioBrowseView;

    /**
     * @brief Method to invoke constructor of RadioPlayingPresenterImpl.
     * @throws Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test onWaveBandChanged.
     */
    @Test
    public void test_onWaveBandChanged() {
        mRadioBrowsePresenterImp.onWaveBandChanged(mSourceStateInfo);
        verify(mIradioBrowseView, atLeastOnce()).onWaveBandChanged(mSourceStateInfo);
    }

}