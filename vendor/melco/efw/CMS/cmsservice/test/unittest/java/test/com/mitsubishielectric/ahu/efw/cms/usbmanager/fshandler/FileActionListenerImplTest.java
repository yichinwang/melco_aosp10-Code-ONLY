/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;

import org.junit.Test;
import org.mockito.Mockito;

public class FileActionListenerImplTest {

    @Test
    public void onEventWithNullFsManager() {
        FileActionListenerImpl fileActionListener = new FileActionListenerImpl();
        assertFalse(fileActionListener.onEvent(0));
    }

    @Test
    public void onEventWithNonNullFsManager() {
        FsFsmManager mock = Mockito.mock(FsFsmManager.class);
        doReturn(true).when(mock).fileCreated();
        FileActionListenerImpl fileActionListener = new FileActionListenerImpl();
        fileActionListener.setFsFsmManager(mock);
        assertTrue(fileActionListener.onEvent(0));
    }

}
