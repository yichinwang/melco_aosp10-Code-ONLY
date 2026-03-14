/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import android.text.TextUtils;

/** ExtNetService result code constants. */
public enum ResultCode {

    /** Value indicates successful result */
    RC_OK(2),

    /** Value indicates error result */
    RC_ERROR(3),

    /** Value indicates binder is not set */
    RC_BINDER_IS_DEAD(4),

    /** Value indicates if result remote exception */
    RC_REMOTE_EXCEPTION(5),

    /** Value indicates error result */
    RC_INCORRECT_PARAMETERS(6),

    /** Value indicates binder is null */
    RC_BINDER_IS_NULL(7),

    /** Collision of uuid during adding entity */
    RC_UUID_COLLISION(8),

    /** Passed uuid does not exist */
    RC_UUID_DOES_NOT_EXIST(9),

    /** Value indicates if listener null */
    RC_LISTENER_IS_NULL(10),

    /** Value indicates if not found entity by uuid */
    RC_ENTITY_NOT_FOUND_BY_UUID(11),

    /** Value indicates if not found interface by entity */
    RC_INTERFACE_NOT_FOUND_BY_ENTITY(12),

    /** Value indicates if nothing to remove */
    RC_NOTHING_TO_REMOVE(13),

    /** Value indicates if operation end by timeout */
    NO_RESPONSE(14),

    /**
     * Change entity request was received but ENS faced with error during interaction with Entity's
     * controller. In this case controller will be removed and related entity chain also.
     */
    RC_ENTITY_CONTROLLER_ERROR(15),

    /** Entity cannot be set available because lower entities are unavailable. */
    RC_LOWER_NODE_ARE_UNAVAILABLE(16),

    /** Entity's controller reject required changes */
    RC_REJECTED_BY_CONTROLLER(17),

    /** Value indicates if result security exception */
    RC_SECURITY_EXCEPTION(18),

    /** Value indicates PPP secrets init error, it is an intermediate action before PPP connect */
    RC_PPPSECRETS_ERROR(19);

    private int mCode;

    ResultCode(int code) {
        this.mCode = code;
    }

    public int getCode() {
        return mCode;
    }

    public static String getStringRepresentationFor(int code) {
        String result = null;
        for (ResultCode c : ResultCode.values()) {
            if (c.getCode() == code) {
                result = c.toString();
                break;
            }
        }
        if (TextUtils.isEmpty(result)) {
            result = "Unknown result code";
        }
        return result;
    }
}
