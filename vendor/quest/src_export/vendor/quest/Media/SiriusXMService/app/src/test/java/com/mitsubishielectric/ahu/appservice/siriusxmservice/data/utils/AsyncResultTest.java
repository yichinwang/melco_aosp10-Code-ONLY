/*
 * @file      AsyncResultTest.java
 * @brief     SiriusXM testing class file for AsyncResultTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyEventListener;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief SiriusXM testing class file for AsyncResult.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyEventListener.class,FeatureSetManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class AsyncResultTest {

    /**
     * Member variable to keep class FeatureSetManager.
     */
    @Mock
    Object object;

    AsyncResult asyncResult = new AsyncResult() {
        @Override
        public void success(Object y) {

        }
    };

    /**
     * @brief Method to test asyn call failure.
     */
    @Test
    public void testFailed() {
        asyncResult.failed();
    }

    /**
     * @brief Method to test notifySuccess.
     */
    @Test
    public void testNotifySuccess() {
        asyncResult.notifySuccess(null, object);
    }

    /**
     * @brief Method to test notifySuccess object null case.
     */
    @Test
    public void testNotifySuccessNull() {
        asyncResult.notifySuccess(object, null);
    }
}