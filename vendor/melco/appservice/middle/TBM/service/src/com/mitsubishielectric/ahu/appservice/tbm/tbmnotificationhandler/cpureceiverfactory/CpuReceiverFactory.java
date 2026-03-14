/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;

import java.util.Objects;

/**
 * This class selects concrete factory depending on configuration
 */
public final class CpuReceiverFactory {

    private final ICpuReceiverFactory mFactory;

    public CpuReceiverFactory(IArchitectureProvider architectureProvider) {
        IArchitectureProvider provider = Objects.requireNonNull(architectureProvider,
                "TBM. CpuReceiverFactory parameter is null");
        EArchitectureType architecture = provider.getArchitecture();
        switch (architecture) {
            case ATL_MI:
                mFactory = new AtlMiCpuReceiverFactory();
                break;
            case ATL_HI:
                mFactory = new AtlHiCpuReceiverFactory();
                break;
            case PNET:
                mFactory = new PNetCpuReceiverFactory();
                break;
            default:
                mFactory = null;
                break;
        }
    }

    public ICpuReceiverFactory getCpuReceiverFactory() {
        return mFactory;
    }
}
