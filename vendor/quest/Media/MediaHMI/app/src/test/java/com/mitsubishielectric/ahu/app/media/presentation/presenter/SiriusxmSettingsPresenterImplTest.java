/**
 * @file       SiriusxmSettingsPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmSettingsPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.model.ISiriusxmSettingsModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISiriusxmSettingsView;
import com.mitsubishielectric.ahu.app.media.domain.model.SiriusxmSettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISiriusxmSettingsView;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmSettingsPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmSettingsPresenterImpl.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmSettingsPresenterImplTest {
    /**
     * Variable to store mock object of SiriusxmSettingsPresenterImpl
     */
    @InjectMocks
    SiriusxmSettingsPresenterImpl mSiriusxmSettingsPresenter;

    /**
     * Variable to store mock object of ISiriusxmSettingsModel
     */
    @Mock
    private ISiriusxmSettingsModel mSiriusxmSettingsModel;

    /**
     * variable store object of ISiriusxmSettingsView
     */
    @Mock
    private ISiriusxmSettingsView mSiriusxmSettingsView;

    /**
     * Variable to store SiriusxmSettingsListItems
     */
    @Mock
    private List<SiriusxmSettingsListItem> mSiriusxmSettingsListItems;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test constructor.
     */
    @Test
    public void test_SiriusxmSettingsPresenterImpl() {
        mSiriusxmSettingsPresenter = new SiriusxmSettingsPresenterImpl(mSiriusxmSettingsView);
    }

    /**
     * @brief Method to test getAvailableSiriusxmSettingsListCategory() for verify.
     */
    @Test
    public void test_getAvailableSiriusxmSettingsListCategory() {
        mSiriusxmSettingsPresenter.getAvailableSiriusxmSettingsListCategory();
    }

}
