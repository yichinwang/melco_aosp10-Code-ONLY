/*
 * @file      QueueTest.java
 * @brief     SiriusXM testing class file for Queue.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abdul Azeez H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue;

import static org.powermock.api.mockito.PowerMockito.mock;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit Test class for Queue.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Queue.class, LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)

public class QueueTest {

    /**
     * Member variable for Queue.
     */
    @InjectMocks
    private Queue mQueue;

    @Test
    public void test_add() throws Exception {
        QueueItem E = mock(QueueItem.class);
        mQueue.add(E);
    }

    @Test
    public void test_addAndgetQueueItem() throws Exception {
        QueueItem E = mock(QueueItem.class);
        mQueue.addAndgetQueueItem(E);
    }

    @Test
    public void test_getAndRemoveFirstItem() throws Exception {
        mQueue.getAndRemoveFirstItem();
    }

    @Test
    public void test_getItemAndRemove() throws Exception {
        mQueue.getItemAndRemove(1);
    }

    @Test
    public void test_set() throws Exception {
        QueueItem E = mock(QueueItem.class);
        mQueue.set(E);
    }

    @Test
    public void test_size() throws Exception {
        mQueue.size();
    }

}
