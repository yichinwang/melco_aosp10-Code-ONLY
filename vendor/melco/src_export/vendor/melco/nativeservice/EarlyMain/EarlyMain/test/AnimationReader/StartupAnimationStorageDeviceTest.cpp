/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupAnimationStorageDevice.h"

#include <gtest/gtest.h>

using com::mitsubishielectric::ahu::earlymain::impl::StartupAnimationStorageDevice;

TEST(StartupAnimationStorageDeviceTest, trigger_ctor) { StartupAnimationStorageDevice device; }

TEST(StartupAnimationStorageDeviceTest, trigger_all_destructors_for_different_memory_types)
{
    auto device{std::make_unique<StartupAnimationStorageDevice>()};
}
