/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ProxyConfigId.h"

#include <gtest/gtest.h>

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ProxyConfigIdTest : public ::testing::Test {
};

TEST_F(ProxyConfigIdTest, trigger_all_destructors_for_different_memory_types)
{
    auto proxyConfigId1{std::make_unique<ProxyConfigId>()};
    auto proxyConfigId2{std::make_unique<ProxyConfigId>(std::vector<uint8_t>{})};
}

TEST_F(ProxyConfigIdTest, must_detect_valid_TYPE4_proxy_config)
{
    ProxyConfigId proxyConfigId1{{0x56, 0x45, 0x30, 0x30}};
    ProxyConfigId proxyConfigId2{{0x56, 0x45, 0x30, 0x30, 0x30}};

    ProxyConfigId proxyConfigId3{{0x00, 0x45, 0x30, 0x30}};
    ProxyConfigId proxyConfigId4{{0x01, 0x45, 0x30, 0x30}};

    ASSERT_TRUE(proxyConfigId1.isType4());
    ASSERT_TRUE(proxyConfigId2.isType4());

    ASSERT_FALSE(proxyConfigId3.isType4());
    ASSERT_FALSE(proxyConfigId4.isType4());
}

TEST_F(ProxyConfigIdTest, must_detect_valid_TYPE13_proxy_config)
{
    ProxyConfigId proxyConfigId1{{0x00}};
    ProxyConfigId proxyConfigId2{{0x01}};

    ASSERT_TRUE(proxyConfigId1.isType13());
    ASSERT_TRUE(proxyConfigId2.isType13());
}

TEST_F(ProxyConfigIdTest, must_detect_invalid_proxy_config)
{
    ProxyConfigId proxyConfigId1{{}};
    ProxyConfigId proxyConfigId2{{0x02}};

    ASSERT_FALSE(proxyConfigId1.isValid());
    ASSERT_FALSE(proxyConfigId2.isValid());
}

TEST_F(ProxyConfigIdTest, proxy_configs_with_different_data_must_not_be_equal)
{
    ProxyConfigId proxyConfigId1{{0x00}};
    ProxyConfigId proxyConfigId2{{0x01}};

    ASSERT_TRUE(proxyConfigId1 != proxyConfigId2);
}

TEST_F(ProxyConfigIdTest, default_constructed_object_has_empty_data)
{
    ProxyConfigId proxyConfigId{};
    ASSERT_TRUE(proxyConfigId.getData().empty());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
