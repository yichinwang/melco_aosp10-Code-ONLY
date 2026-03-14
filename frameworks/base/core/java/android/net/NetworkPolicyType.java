/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.net;

/**
 * Enumeration of available network policy rules types.
 *
 */
public enum NetworkPolicyType {

    /**
     * The rule of that type represents exact application AID.
     */
    AID,

    /**
     * The rule of that type represents package regexp.
     */
    PACKAGE_MATCHES,

    /**
     * The rule of that type represents exact package name.
     */
    PACKAGE_BELONGS

}
