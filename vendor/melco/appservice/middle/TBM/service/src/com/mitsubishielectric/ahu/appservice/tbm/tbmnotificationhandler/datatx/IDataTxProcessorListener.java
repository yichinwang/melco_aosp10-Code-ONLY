/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.appservice.tbm.EDataTXStatus;

/**
 * This inteface is intended to be used when call state is changed
 */
public interface IDataTxProcessorListener {
    /**
     * This method is called when DataTx status is changed.
     * @param eDataTXStatus type of a DataTx
     */
    void onDataTxChanged(EDataTXStatus eDataTXStatus);
}
