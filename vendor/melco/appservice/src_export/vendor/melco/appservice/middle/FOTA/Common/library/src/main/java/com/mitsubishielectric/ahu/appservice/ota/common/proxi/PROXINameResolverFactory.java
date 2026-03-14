/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.proxi;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

/**
 * Factory class to create PROXI name resolver instance.
 */
public class PROXINameResolverFactory {
    public static IPROXINameResolver getInstance(String architecture) {
        IPROXINameResolver proxiNameResolver;

        switch(architecture) {
        case MelcoPL.CAN_ARCH_ALT_LO:
            proxiNameResolver = new AtlLoResolver();
            break;
        case MelcoPL.CAN_ARCH_ALT_MI:
            proxiNameResolver = new AtlMiResolver();
            break;
        case MelcoPL.CAN_ARCH_ALT_HI:
            proxiNameResolver = new AtlHiResolver();
            break;
        case MelcoPL.CAN_ARCH_PNET:
            proxiNameResolver = new PNETResolver();
            break;
        case MelcoPL.CAN_ARCH_CUSW:
            proxiNameResolver = new CUSWResolver();
            break;
        default:
            proxiNameResolver = new DefaultResolver();
            break;
        }
        return proxiNameResolver;
    }
}
