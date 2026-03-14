package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import android.os.ParcelUuid;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;

/**
 * Default controller for Entities. It is used when plugin does not register any controllers for
 * entities. And EntityManager will apply default controller rules entities changes.
 */
public class DefaultController extends IEntityController.Stub {

    /**
     * If Entity does not have correct controller then availability should be changed by any
     * request.
     */
    @Override
    public boolean requestSetAvailable(ParcelUuid id, boolean available) {
        return true;
    }

    /**
     * If Entity does not have correct controller then any extra data can be set except case if key
     * is <code>null</code> or empty.
     */
    @Override
    public boolean requestSetExtraData(ParcelUuid id, String key, String value) {
        return !TextUtils.isEmpty(key);
    }

    /**
     * If Entity does not have correct controller then any flag can be set and unset except case
     * when flag is <code>null</code> or empty.
     */
    @Override
    public boolean requestSetFlag(ParcelUuid id, String flag, boolean addNotRemove) {
        return !TextUtils.isEmpty(flag);
    }

    /** If Entity does not have correct controller then Entity should be removed by any request. */
    @Override
    public boolean requestRemove(ParcelUuid parcelUuid) {
        return true;
    }
}
