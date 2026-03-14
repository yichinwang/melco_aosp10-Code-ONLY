/*
 * @file      Queue.java
 * @brief     This class used to add basic queue operations.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.UserNotification;

import java.util.PriorityQueue;


/**
 * @brief Implementation for Queue class.
 *        This class used to add basic queue operations..
 */
public class Queue<E> {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * variable for keeping the priority queue.
     */
    private PriorityQueue<QueueItem<E>> mPriorityQueue;

    public Queue() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mPriorityQueue = new PriorityQueue<>();
    }

    /**
     * @brief Inserts the specified element into this priority queue.
     * @param  queueItem : Variable to keeping the element add to queue.
     */
    public void add(E queueItem) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "add");
        mPriorityQueue.add(new QueueItem<>(generateQid(queueItem), queueItem));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "added");
        TraceLog.exitLog();
    }

    /**
     * @brief  Inserts the specified element into this priority queue and return a queue item.
     * @param  queueItem : Variable to keeping the element add to queue.
     * @return QueueItem<E /> : Queue item.
     */
    public QueueItem<E> addAndgetQueueItem(E queueItem) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "addAndgetQueueItem");
        QueueItem<E> item = new QueueItem<>(generateQid(queueItem), queueItem);
        mPriorityQueue.add(item);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "item: " + item.getQueueId()
                + " obj: " + item.getQueueValue());
        TraceLog.exitLog();
        return item;
    }

    /**
     * @brief Method used to generate a unique queue id.
     * @param queueItem : Queue item.
     * @return int : Queue id.
     */
    private int generateQid(E queueItem) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "generateQid");
        UserNotification qItem = (UserNotification) queueItem;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "generateQid" + qItem.hashCode());
        TraceLog.exitLog();
        return qItem.hashCode();
    }

    /**
     * @brief Method to check the queue is empty or not.
     * @return boolean : True/False represents queue is empty or not.
     */
    public boolean checkQueueEmpty() {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "checkQueueEmpty");
        return !mPriorityQueue.isEmpty();
    }

    /**
     * @brief  Retrieves and removes the head of this queue,
     *         or returns {@code null} if this queue is empty.
     * @return QueueItem<E /> : the head of this queue, or {@code null} if this queue is empty.
     */
    public QueueItem<E> getAndRemoveFirstItem() {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "getAndRemoveFirstItem");
        return mPriorityQueue.poll();
    }

    /**
     * @brief Method used to get the queue item and remove that particular item from queue.
     * @param queueId : Queue id.
     * @return Object : Queue item.
     */
    public Object getItemAndRemove(int queueId) {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "getItemAndRemove" + queueId);
        TraceLog.entryLog();
        QueueItem<E> queueItem = null;
        for (QueueItem<E> item : mPriorityQueue) {
            if (queueId == item.getQueueId()) {
                queueItem = item;
                if (checkQueueEmpty()) {
                    boolean isRemoved = mPriorityQueue.remove(queueItem);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Queue item removed" + isRemoved);
                }
                break;
            }
        }
        TraceLog.exitLog();
        return queueItem;
    }

    /**
     * @brief Method used to get the queue item from queue.
     * @param queueId : Queue id.
     * @return Object : Queue item.
     */
    public Object getValue(int queueId) {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "getValue" + queueId);
        TraceLog.entryLog();
        Object value = null;
        for (QueueItem<E> item : mPriorityQueue) {
            if (queueId == item.getQueueId()) {
                value = item.getQueueValue();
                break;
            }
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method used to add an item to queue.
     * @param item : Queue item.
     */
    public void set(QueueItem<E> item) {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "set");
        mPriorityQueue.add(item);
    }

    /**
     * @brief Method is used to get the size of the queue.
     * @return Int : Size of the queue.
     */
    public int size() {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "size");
        return mPriorityQueue.size();
    }

    /**
     * @brief Method to clear the queue.
     */
    public void clearQueue() {
        mLogUtility.info(SiriusServiceLogIds.QUEUE, "clearQueue");
        if (!mPriorityQueue.isEmpty()) {
            mPriorityQueue.clear();
        }
    }
}
