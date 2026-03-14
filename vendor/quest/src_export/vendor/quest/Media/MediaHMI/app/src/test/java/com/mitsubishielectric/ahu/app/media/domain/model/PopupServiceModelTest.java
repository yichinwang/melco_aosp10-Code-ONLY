/**
 * @file       popupServiceModelTest.java
 * @brief      This file contains test implementation of popupServiceModelTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sumesh SS
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class,PopupManager.class, LogUtility.class})

public class PopupServiceModelTest {

    /**
     * Variable to store object of IpopupServiceModel
     */

    IPopupServiceModel sPopupModel;

    /**
     * Variable to store object of PopupObject
     */
    @Mock
    PopupObject mPopupObject;

    /**
     * Variable to store object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store object of PopupManager
     */
    @Mock
    PopupManager mPopupManager;

    /**
     * Variable to store object of popupServiceModel
     */
    IPopupServiceModel popupServiceModel;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws RemoteException {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(PopupManager.class);

        MockitoAnnotations.initMocks(this);
        popupServiceModel = PopupServiceModel.getInstance();

        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(true);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        ExtPopupReqInfo extPopupReqInfo=mock(ExtPopupReqInfo.class);
        when(mPopupObject.getExtPopupReqInfo()).thenReturn(extPopupReqInfo);
        ExtPopupNotificationListener extPopupNotificationListener=mock(ExtPopupNotificationListener.class);
        when(mPopupObject.getExtPopupNotificationListener()).thenReturn(extPopupNotificationListener);
        when(mPopupManager.show(extPopupReqInfo,extPopupNotificationListener)).thenReturn(100);
        when(mPopupObject.getPopupHandlerLister()).thenReturn(mock(PopupHandlerListener.class));
    }

    /**
     * @brief Method to test getInstance.
     **/
    @Test
    public void testGetInstance() throws Exception {
        sPopupModel = PopupServiceModel.getInstance();
        Assert.assertNotNull(sPopupModel);
    }

    /**
     * @brief Method to test showPopup.
     **/
    @Test
    public void testShowPopup() throws Exception {

        int result = popupServiceModel.showPopup(mPopupObject);
        Assert.assertEquals(100, result);

        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(false);
        popupServiceModel.showPopup(mPopupObject);

        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(true);
        doThrow(RemoteException.class).when(mPopupManager).show(any(), any());
        popupServiceModel.showPopup(mPopupObject);
        doThrow(IllegalArgumentException.class).when(mPopupManager).show(any(), any());
        popupServiceModel.showPopup(mPopupObject);
    }

    /**
     * @brief Method to test cancelPopup.
     **/
    @Test
    public void testCancelPopup() throws Exception {
        when(mPopupManager.cancel(100,true)).thenReturn(true);
        boolean result = popupServiceModel.cancelPopup(100);
        Assert.assertEquals(true, result);

        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(false);
        popupServiceModel.cancelPopup(100);

        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(true);
        doThrow(IllegalArgumentException.class).when(mPopupManager).cancel(anyInt(), anyBoolean());
        popupServiceModel.cancelPopup(100);
        doThrow(RemoteException.class).when(mPopupManager).cancel(anyInt(), anyBoolean());
        popupServiceModel.cancelPopup(100);
    }

    /**
     * @brief Method to test updatePopup.
     **/
    @Test
    public void testUpdatePopup() throws Exception {

        when(mPopupManager.update(100,null)).thenReturn(true);
        boolean result = popupServiceModel.updatePopup(100, null);
        Assert.assertEquals(true, result);

        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(false);
        popupServiceModel.updatePopup(100, null);

        when(mServiceInterfaceManager.getPopupBindStatus()).thenReturn(true);
        doThrow(IllegalArgumentException.class).when(mPopupManager).update(anyInt(), any());
        popupServiceModel.updatePopup(100, null);
        doThrow(RemoteException.class).when(mPopupManager).update(anyInt(), any());
        popupServiceModel.updatePopup(100, null);


    }

}