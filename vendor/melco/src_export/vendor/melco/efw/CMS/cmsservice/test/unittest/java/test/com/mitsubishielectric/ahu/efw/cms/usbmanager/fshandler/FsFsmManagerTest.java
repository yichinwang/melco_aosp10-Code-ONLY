/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.STOP;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.FILE_CREATED;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.START;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import com.mitsubishielectric.ahu.efw.cms.common.statemachine.GenericFsmController;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class FsFsmManagerTest {

    public static final int SOME_ACTION_MASK = 0x404;
    private FsFsmManager mFsFsmManager;
    private GenericFsmController mFsmController;

    @Before
    public void setUp() throws Exception {
        mFsmController = Mockito.mock(GenericFsmController.class);
        mFsFsmManager = new FsFsmManager(mFsmController);
    }

    @Test
    public void start() {
        mFsFsmManager.start();
        Mockito.verify(mFsmController).handleEvent(eq(START));
    }

    @Test
    public void error() {
        mFsFsmManager.stop();
        Mockito.verify(mFsmController).handleEvent(eq(STOP));
    }

    @Test
    public void fileCreated() {
        mFsFsmManager.fileCreated();
        Mockito.verify(mFsmController).handleEvent(eq(FILE_CREATED));
    }

}