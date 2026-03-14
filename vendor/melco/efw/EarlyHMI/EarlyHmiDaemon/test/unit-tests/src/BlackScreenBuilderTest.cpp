/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BlackScreenBuilder.h"
#include "app_consts.h"
#include <cutils/properties.h>
#include <gtest/gtest.h>

using ::com::mitsubishielectric::ahu::earlyhmi::impl::BlackScreenBuilder;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_BLACK;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ScreenEntity;

TEST(Early_HMI_Daemon_Black_screen, testGetID)
{
    std::shared_ptr<BlackScreenBuilder> builder = std::make_shared<BlackScreenBuilder>();
    ASSERT_EQ(SCREEN_ID_BLACK, builder->getId());
}

TEST(Early_HMI_Daemon_Black_screen, testBuild)
{
    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<BlackScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}
