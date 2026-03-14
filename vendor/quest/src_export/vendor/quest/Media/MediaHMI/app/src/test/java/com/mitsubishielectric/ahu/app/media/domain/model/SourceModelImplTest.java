/**
 * @file       SourceModelImplTest.java
 * @brief      This file contains test implementation of SourceModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourcePresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.mock;

/**
 * @brief Test for SourceModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SourceModelImpl.class, LogUtility.class})

public class SourceModelImplTest {

    /**
     * Variable to store object of SourceModelImpl
     */
    SourceModelImpl mSourceModelImpl;

    /**
     * Variable to store mock object of ISourcePresenter
     */
    @Mock
    ISourcePresenter sourcePresenter;

    /**
     * @brief Method to invoke the constructor of SourceModelImpl
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void setup() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        mSourceModelImpl = new SourceModelImpl(sourcePresenter);
    }
}
