/**
 * @file        SiriusxmBasePopupHandlerTest.java
 * @brief       This file contains test implementation of SiriusxmBasePopupHandler class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abdul Azeez H
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.model.SiriusxmSettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBlockExplicitModalPopup;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for SiriusxmSettingsPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class SiriusxmBasePopupHandlerTest {

    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(mock(LogUtility.class));
    }

    @Test
    public void test_constructor() {
        SiriusxmBasePopupHandler handler = new SiriusxmBlockExplicitModalPopup(mock(Context.class));
    }
}
