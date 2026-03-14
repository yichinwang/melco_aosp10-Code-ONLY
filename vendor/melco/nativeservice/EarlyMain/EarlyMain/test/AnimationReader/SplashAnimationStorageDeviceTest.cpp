/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SplashAnimationStorageDevice.h"

#include <gtest/gtest.h>

using com::mitsubishielectric::ahu::earlymain::impl::SplashAnimationStorageDevice;

TEST(SplashAnimationStorageDeviceTest, trigger_ctor) { SplashAnimationStorageDevice device; }

TEST(SplashAnimationStorageDeviceTest, trigger_all_destructors_for_different_memory_types)
{
    auto device{std::make_unique<SplashAnimationStorageDevice>()};
}
