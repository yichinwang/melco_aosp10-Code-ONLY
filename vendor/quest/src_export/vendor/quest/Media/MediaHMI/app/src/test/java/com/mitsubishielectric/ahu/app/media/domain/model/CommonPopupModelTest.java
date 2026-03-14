package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.mockito.configuration.IMockitoConfiguration;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

/**
 * @brief Test for CommonPopupModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class CommonPopupModelTest {

    /**
     * Variable to store object of MediaKeySenseManager
     */
    CommonPopupModel mCommonPopupModel;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mCommonPopupModel = new CommonPopupModel(mock(CommonPopupPresenter.class));
    }


    /**
     * Method to test CommonPopupModel.
     **/
    @Test
    public void testCommonPopupModel() throws Exception {
    }
}