/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.cms;

/**
 * @deprecated Class was wrongly placed at library. Public constants are used by another services
 *     but after migration to MediaHubDescriptor they will not be used and class will be dropped.
 */
@Deprecated
public abstract class CmsUsbDevice {

    /** Invalid port number in the device collection */
    @Deprecated public static final int INVALID_VAL = -1;

    /** Front port constant for MediaHub hardware of BEV500 HU */
    @Deprecated public static final int FRONT_PORT_BEV500 = 1;

    /** Rear port constant for MediaHub hardware */
    @Deprecated public static final int REAR_PORT = 2;
    /** Front port constant for MediaHub hardware */
    @Deprecated public static final int FRONT_PORT = 3;
}
