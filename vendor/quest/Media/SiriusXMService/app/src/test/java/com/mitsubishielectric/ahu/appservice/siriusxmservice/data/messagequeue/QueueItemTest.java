/*
 * @file      QueueItemTest.java
 * @brief     SiriusXM testing class file for QueueItem.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abdul Azeez H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import static java.lang.Math.E;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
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
 * @brief Junit Test class for Queue.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({QueueItem.class, LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)

public class QueueItemTest {

    QueueItem queueItem = new QueueItem(1,E);

    /**
     * @brief Method to test compareTo().
     */
    @Test
    public void test_compareTo() throws Exception{
        QueueItem o = mock(QueueItem.class);
        queueItem.compareTo(o);
    }

    /**
     * @brief Method to test equals().
     */
    @Test
    public void test_equals() throws Exception{
        Object obj = mock(Object.class);
        queueItem.equals(obj);
    }

    /**
     * @brief Method to test hashCode().
     */
    @Test
    public void test_hashCode() throws Exception{
        queueItem.hashCode();
    }

    /**
     * @brief Method to test getQueueId().
     */
    @Test
    public void test_getQueueId() throws Exception{
          queueItem.getQueueId();
    }

    /**
     * @brief Method to test getQueueValue().
     */
    @Test
    public void test_getQueueValue() throws Exception{
        queueItem.getQueueValue();
    }

}
