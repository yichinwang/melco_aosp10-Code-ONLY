/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MelcoCertProvidersRegistry.h"

int64_t MelcoCertProvidersRegistry::createMelcoCertProvider()
{
    std::unique_ptr<MelcoCertProvider> pMcp = std::make_unique<MelcoCertProvider>();
    std::size_t handle =  std::hash<std::unique_ptr<MelcoCertProvider>>()(pMcp);
    mRegistry.insert(std::make_pair(static_cast<int64_t>(handle), std::move(pMcp)));
    return static_cast<int64_t>(handle);
}

MelcoCertProvider* MelcoCertProvidersRegistry::getMelcoCertProvider(
        const int64_t handle) const
{
    MelcoCertProvider* pMcp = nullptr;
    auto search = mRegistry.find(handle);
    if (search != mRegistry.end()) {
        pMcp = search->second.get();
    }
    return pMcp;
}

void MelcoCertProvidersRegistry::destroyMelcoCertProvider(const int64_t handle)
{
    if (!mRegistry.empty())
    {
        mRegistry.erase(handle);
    }
}

