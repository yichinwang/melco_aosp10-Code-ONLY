/*
 * @file      QueueItem.java
 * @brief     This class represents one queue item.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue;

/**
 * @brief Implementation for QueueItem class.
 *        This class represents one queue item.
 */
public class QueueItem<E> implements Comparable<QueueItem> {

    /**
     * variable for keeping the queue id.
     */
    private int mQueueId;

    /**
     * variable for keeping the queue value.
     */
    private E mQueueValue;

    /**
     * @brief Constructor of QueueItem.
     * @param queueId : Queue id.
     * @param value : Queue value.
     */
    QueueItem(int queueId, E value) {
        this.mQueueId = queueId;
        this.mQueueValue = value;
    }

    /**
    * @brief method is used to compare queue item.
    * @return int : item.
    */
    @Override
    public int compareTo(QueueItem o) {
        return 0;
    }

    /**
     * @brief Method is used to compare with another queue item.
     * @param obj : Object which is required for comparison
     * @return boolean: Returns TRUE if both the objects are same else FALSE
     */
    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    /**
     * @brief Method to generate hashcode QueueItem object.
     * @return int : QueueItem hashcode.
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * @brief Getter for getting queue id.
     * @return int : Queue id.
     */
    public int getQueueId() {
        return mQueueId;
    }

    /**
     * @brief Getter for getting queue value.
     * @return E : Queue value.
     */
    public E getQueueValue() {
        return mQueueValue;
    }

}
