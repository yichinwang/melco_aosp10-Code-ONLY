/**
 * @file        RadioBrowseSelectorModelImplTest.java
 * @brief       This file contains the test implementations for RadioBrowseSelectorModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseSelectorPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

/**
 * @brief Test for RadioBrowseSelectorModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        RadioBrowseSelectorModelImpl.class
})

public class RadioBrowseSelectorModelImplTest {

    /**
     * Variable to store IRadioBrowseSelectorPresenter instance.
     */
    @Mock
    IRadioBrowseSelectorPresenter mIRadioBrowseSelectorPresenter;

    /**
     * Variable to store IMediaBasePresenter instance.
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store RadioBrowseSelectorModelImpl instance.
     */
    @Mock
    RadioBrowseSelectorModelImpl radioBrowseSelectorModelImpl;

    /**
     * Variable to store RadioBrowseSelectorModelImpl instance.
     */
    RadioBrowseSelectorModelImpl radioBrowseSelectorModelImpl2;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        try {
            Field stepPresenterField = RadioBrowseSelectorModelImpl.class.getDeclaredField("mIRadioBrowseSelectorPresenter");
            FieldSetter.setField(radioBrowseSelectorModelImpl, stepPresenterField, mIRadioBrowseSelectorPresenter);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to test setValue
     *
     */
    @Test
    public void test_setValue(){
        radioBrowseSelectorModelImpl2 = new RadioBrowseSelectorModelImpl(mIRadioBrowseSelectorPresenter);
    }

}

