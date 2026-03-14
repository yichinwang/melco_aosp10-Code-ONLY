package com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup;

import android.content.Intent;


import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.Mockito.*;
@RunWith(PowerMockRunner.class)
@PrepareForTest(PopupManager.class)
public class PopupControlManagerTest {
    @Mock
    PopupControlManager POP_UP_MANAGER;
    @Mock
    LogUtility mLoggerInstance;
    @Mock
    ArrayList<IPopupControlListener> mPopupControlListener;
    @Mock
    HashMap<Integer, Integer> mPopupIdReceiptNumber;
    @Mock
    ExtPopupNotificationListener mPopuplistener;


    @Mock
    ExtPopupReqInfo extPopupReqInfo;

    @Mock
    PopupManager popupManager;
    PopupControlManager popupControlManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PopupManager.class);

        when(PopupManager.getInstance()).thenReturn(popupManager);
        popupControlManager=PopupControlManager.getInstance();
    }

    @Test
    public void testShow() throws Exception {

        int result = popupControlManager.show(0,extPopupReqInfo);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testCancel() throws Exception {
        boolean result = popupControlManager.cancel(0, true);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testUpdate() throws Exception {
        boolean result = popupControlManager.update(0, null);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testAddObserver() throws Exception {
        boolean result = popupControlManager.addObserver(null);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testRemoveObserver() throws Exception {
        boolean result = popupControlManager.removeObserver(null);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testGetReceiptNumber() throws Exception {
        int result = popupControlManager.getReceiptNumber(null);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetPopupBinder() throws Exception {
        popupControlManager.setPopupBinder(null);
    }

    @Test
    public void testCreateIntent() throws Exception {
         popupControlManager.createIntent();

    }

    @Test
    public void testRegisterIntent() throws Exception {
        boolean result = popupControlManager.registerIntent(mock(Intent.class), 0);
        Assert.assertEquals(false, result);
    }


}