/**
 * @file SettingsPresenterImplTest.java
 * @brief This file contains test implementation of SettingPresenterImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Gokul
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.domain.model.IPopupServiceModel;
import com.mitsubishielectric.ahu.app.media.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SettingsPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PopupServicePresenterTest {

    /**
     * Instance of IPopupServicePresenter
     */
    private IPopupServicePresenter mPopupPresenter;

    /**
     * Instance of IPopupServiceModel
     */
    @Mock
    private IPopupServiceModel mPopupModel;

    @Mock
    private ExtPopupReqInfo mPopupObject;

    @Mock
    private ExtPopupUpdateInfo mExtPopupUpdateInfo;
    private LogUtility logUtility;

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mPopupPresenter = PopupServicePresenter.getInstance();
        Whitebox.setInternalState(mPopupPresenter, "mPopupModel", mPopupModel);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_int() {
        Assert.assertNotNull(PopupServicePresenter.getInstance());
    }


    /**
     * @brief Method to test update popup.
     */
    @Test
    public void test_updatePopup() {
        mPopupPresenter.updatePopup(12, mExtPopupUpdateInfo);
        mPopupModel.updatePopup(12, mExtPopupUpdateInfo);
        verify(mPopupModel, atLeastOnce()).updatePopup(12, mExtPopupUpdateInfo);
    }

    /**
     * @brief Method to test show popup.
     */
    @Test
    public void test_showPopUp() {
        PopupObject popupObject = new PopupObject(mPopupObject,
                null,
                null);
        mPopupPresenter.showPopup(popupObject);
        verify(mPopupModel, atLeastOnce()).showPopup( popupObject);
    }


    /**
     * @brief Method to test show popup.
     */
    @Test
    public void test_showPopup_true() {
        PopupObject popupObject = new PopupObject(mPopupObject,
                null,
                null);
        mPopupPresenter.showPopup(popupObject);
        mPopupModel.showPopup(popupObject);
        verify(mPopupModel, atLeastOnce()).showPopup(popupObject);
    }

    /**
     * @brief Method to test cancel popup.
     */
    @Test
    public void test_cancelPopUp() {
        PopupObject popupObject = new PopupObject(mPopupObject,
                null,
                null);
        mPopupPresenter.cancelPopup(0);
        mPopupModel.cancelPopup(0);
        verify(mPopupModel, atLeastOnce()).cancelPopup(0);
    }

    /**
     * @brief Method to test update popup.
     */
    @Test
    public void test_updatePopup_true() {
        ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();
        mPopupPresenter.updatePopup(0, extPopupUpdateInfo);
        verify(mPopupModel, atLeastOnce()).updatePopup(0, extPopupUpdateInfo);
    }
}
