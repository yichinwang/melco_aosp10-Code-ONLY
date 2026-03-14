/**
 * @file       IDealerModeServiceManager.java
 * @brief      IDealerModeServiceManager is the interface implementation of DealerModeServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data;

import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceListener;

/**
 * @brief IDealerModeServiceManager is the interface implementation of DealerModeServiceManager.
 */
public interface IDealerModeServiceManager {

    /**
     * @brief This method should be called when CpuComService binder is received.
     */
    void onCpuComBinderReceived();

    /**
     * @brief  This interface provides value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @return String : Value of the kind.
     */
    String getStatus(int kind);

    /**
     * @brief  This interface subscribes the listener of IDealerModeServiceListener.
     * @param  listener : Instance of IDealerModeServiceListener.
     */
    void subscribe(IDealerModeServiceListener listener);

    /**
     * @brief  This interface subscribes the listener of IDealerModeServiceListener.
     * @param  listener : Instance of IDealerModeServiceListener.
     */
    void unsubscribe(IDealerModeServiceListener listener);

    /**
     * @brief  This interface notifies the change in kind value.
     * @param  kind : Kind constant of DealerMode Service.
     * @param  value : Change kind value.
     */
    void notifyStatus(int kind, String value);

    /**
     * @brief This method should be called when VehicleConfigService binder is received.
     */
    void onVehicleConfigServiceBinderReceived();

    /**
     * @brief  This interface set kind value.
     * @param  kind : Kind constant of DealerMode Service.
     * @param  value : Change kind value.
     */
    void setStatus(int kind, int value);

}
