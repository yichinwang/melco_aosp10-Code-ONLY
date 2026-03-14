/**
 * @file       SourcePresenterImplTest.java
 * @brief      This file contains test implementation of SourcePresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.presentation.view.ISourceView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for Subject class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class SourcePresenterImplTest {

    /**
     * Variable to store object of SourcePresenterImpl
     */
    SourcePresenterImpl mSourcePresenterImpl;

    /**
     * Variable to store mock object of ISourceView
     */
    @Mock
    ISourceView mSourceView;
    private LogUtility logUtility;

    /**
     * @brief Method to invoke constructor of SourcePresenterImpl
     */
    @Test
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mSourcePresenterImpl = new SourcePresenterImpl(mSourceView);
    }


}
