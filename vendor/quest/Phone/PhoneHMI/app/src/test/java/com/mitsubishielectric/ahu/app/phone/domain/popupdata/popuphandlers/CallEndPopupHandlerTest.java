/**
 * @file CallEndPopupHandlerTest.java
 * @brief Test class for CallEndPopupHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandhya V K
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 *@brief   This class is for JUNIT test cases of  CallEndPopupHandler.
 */
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, TransferAndStartProjectionPopupHandler.class})
public class CallEndPopupHandlerTest {

    /**
     * Instance of mCallEndPopupHandler
     */
    @InjectMocks
    CallEndPopupHandler mCallEndPopupHandler;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        mCallEndPopupHandler = new CallEndPopupHandler();

    }

    /**
     * @brief Test function used to test CheckCallTransferPopups
     */
    @Test
    public void testCheckCallTransferPopups() throws Exception {
        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap = new HashMap<>();

        TransferAndStartProjectionPopupHandler handler;
        PowerMockito.mockStatic(TransferAndStartProjectionPopupHandler.class);
        handler = mock(TransferAndStartProjectionPopupHandler.class);

        receiptInstanceMap.put(1, handler);
        when(handler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);

        mCallEndPopupHandler.checkCallTransferPopups();
    }

    @Test
    public void testCheckCallTransferPopups_nulll() throws Exception {
        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap = new HashMap<>();

        TransferAndStartProjectionPopupHandler handler;
        PowerMockito.mockStatic(TransferAndStartProjectionPopupHandler.class);
        handler = mock(TransferAndStartProjectionPopupHandler.class);

        receiptInstanceMap.put(null, handler);
        when(handler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);

        mCallEndPopupHandler.checkCallTransferPopups();
    }
}