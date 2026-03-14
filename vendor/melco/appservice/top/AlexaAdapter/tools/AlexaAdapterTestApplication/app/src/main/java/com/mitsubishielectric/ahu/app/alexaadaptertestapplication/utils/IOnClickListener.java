/**
 * @file       IOnClickListener.java
 * @brief      Interfaces for Click Listener.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common.TestData;

public interface IOnClickListener {
    /**
     * @brief Method to notify item click.
     * @param data : object of clicked data.
     */
    void onItemClick(TestData data);
}
