/**
 * @file        DabPopupModelImplTest.java
 * @brief       This file contains the test implementation
 *              of the DabPopupModelImplTest class
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */
package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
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
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Implementation for DabPopupModelImplTest class.
 *        It contains the test implementation of the DabPopupModelImpl tests.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, PopupManager.class,DabPopupModelImpl.class})

public class DabPopupModelImplTest {

    /**
     * Variable to Store the RadioHmiServiceInterface object
     */
    @Mock
    RadioHmiServiceInterface sRadioHmiServiceInterface;

    /**
     * Variable to Store the Context.
     */
    @Mock
    Context mContext;

    /**
     * Variable to Store the ExtPopupReqInfo object.
     */
    @Mock
    ExtPopupReqInfo mReqInfo;

    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;


    /**
     * Variable to Store the ExtPopupNotificationListener.
     */
    @Mock
    ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * Variable to Store the Hashmap of mPopupStatusList
     */
    @Mock
    HashMap<Integer, Integer> mPopupStatusList;

    /**
     * Variable to Inject the Instance of  DabPopupModelImpl.
     */
    @InjectMocks
    DabPopupModelImpl dabPopupModelImpl;


    /**
     * Mock instance of ExtPopupReqInfo.
     */
    @Mock
    ExtPopupReqInfo mPopupReqInfo;



    /**
     * @brief Method to invoke constructor of DabPopupModelImplTest
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        when(serviceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager=mock(PopupManager.class);

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.cancel(0,true)).thenReturn(true);

    }

    /**
     * @brief Method to check getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        DabPopupModelImpl result = DabPopupModelImpl.getInstance(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check showPopup()
     */
    @Test
    public void testShowPopup() throws Exception {
        int result = dabPopupModelImpl.showPopup(0, null, null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check showFunctionNotAvailablePopup()
     */
    @Test
    public void test_showFunctionNotAvailablePopup() throws Exception {
        when(ServiceInterfaceManager.getInstance().getPopupBindStatus()).thenReturn(false);
        int result = dabPopupModelImpl.showPopup(MediaConstants.POPUP_TYPE_FUNCTION_NOT_AVAILABLE,
                null, null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check showServiceNotAvailablePopup()
     */
    @Test
    public void test_showServiceNotAvailablePopup() throws Exception {
        when(ServiceInterfaceManager.getInstance().getPopupBindStatus()).thenReturn(false);
        int result = dabPopupModelImpl.showPopup(MediaConstants.POPUP_TYPE_SERVICE_NOT_AVAILABLE,
                null, null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check dismissPopup()
     */
    @Test
    public void testDismissPopup() throws Exception {
        boolean result = dabPopupModelImpl.dismissPopup(0);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check dismissAllPopup()
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        HashMap<Integer, Integer> mDabPopupStatusList = new HashMap<>();
        mDabPopupStatusList.put(
                MediaConstants.POPUP_TYPE_FUNCTION_NOT_AVAILABLE,MediaConstants.DEFAULT_SHOWING_STATUS);
        mDabPopupStatusList.put(MediaConstants.POPUP_TYPE_SERVICE_NOT_AVAILABLE,
                MediaConstants.DEFAULT_SHOWING_STATUS);
        setPrivateField(mDabPopupStatusList,"mDabPopupStatusList");
        dabPopupModelImpl.dismissAllPopup();
    }

    /**
     * @brief Method to check testRegisterIntent()
     */
    @Test
    public void testRegisterIntent() throws Exception {
        //dabPopupModelImpl.registerIntent(Arrays.<Intent>asList(null), 0);
    }

    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField=dabPopupModelImpl.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(dabPopupModelImpl,field);
    }
}

