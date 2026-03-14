/**
 * @file      ImageQueueItem.java
 * @brief     Lazy image loading QueueItem
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

/**
 * @brief This class is used to store the Image loading details.
 */
class ImageQueueItem {

    /**
     * Field stores contact Id
     */
    private int mContactId;

    /**
     * Field stores position of the contact entry
     */
    private int mPosition;

    /**
     * Field stores the ImageLoadedListener instance
     */
    private ImageLoadedListener mListener;

    /**
     * @brief Constructor of ImageQueueItem
     * @param contactId : contact id from ContactEntry
     * @param position : position of the contact entry
     * @param listener : Listener to send callback to Main Thread
     */
    public ImageQueueItem(int contactId, int position, ImageLoadedListener listener) {
        this.mContactId = contactId;
        this.mPosition = position;
        this.mListener = listener;
    }

    /**
     * @brief Method to get Contact Id
     * @return int : contact Id
     */
    public int getContactId() {
        return mContactId;
    }

    /**
     * @brief Method to get position of contact Entry
     * @return int : contact entry position
     */
    public int getPosition() {
        return mPosition;
    }

    /**
     * @brief Method to get the ImageLoadedListener listener
     * @return ImageLoadedListener : listener instance
     */
    public ImageLoadedListener getListener() {
        return mListener;
    }
}
