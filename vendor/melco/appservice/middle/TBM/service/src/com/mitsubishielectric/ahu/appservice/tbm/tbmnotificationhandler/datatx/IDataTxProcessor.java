/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.appservice.tbm.EDataTXStatus;

/**
 * This interface is intended to be used for receiving notification on DataTx state from V-Cpu
 */
public interface IDataTxProcessor {
    /**
     * This method is called when DataTx status is changed.
     * @param eDataTXStatus type of a DataTx
     */
    void onDataTx(EDataTXStatus eDataTXStatus);
}
