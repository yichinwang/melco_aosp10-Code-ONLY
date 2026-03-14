/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

public interface SystemPropertyListener {
    void onChanged(String property, String current, String previous);
}
