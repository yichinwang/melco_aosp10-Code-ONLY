/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

/**
 * Interface for reading architecture type
 */
public interface IArchitectureProvider {
    /**
     * @return architecture type - EArchitectureType
     */
    EArchitectureType getArchitecture();
}
