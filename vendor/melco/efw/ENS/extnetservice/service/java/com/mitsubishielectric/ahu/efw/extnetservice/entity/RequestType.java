package com.mitsubishielectric.ahu.efw.extnetservice.entity;

import android.os.ParcelUuid;

/**
 * Type of request to change Entity. Entity can be change in two cases. The first is when state of
 * lower entity is changed and this leads to changes in top level entities. The second is when state
 * of entity is requested to be changed by plugin.
 */
public enum RequestType {
    /**
     * In case of {@link RequestType#DIRECT_REQUEST} request EntityManager should always ask {@link
     * IEntityController#requestSetAvailable(ParcelUuid, boolean)}
     */
    DIRECT_REQUEST,
    /**
     * In case of {@link RequestType#LOWER_REQUEST} request EntityManager should ask {@link
     * IEntityController#requestSetAvailable(ParcelUuid, boolean)} but response from controller
     * should be ignored. Because network cannot be used in case if some its part is unavailable.
     */
    LOWER_REQUEST
}
