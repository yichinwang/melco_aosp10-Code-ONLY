/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientType.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

TEST(ClientTypeTest, clientTypeToStr_return_value)
{
    EXPECT_EQ(clientTypeToStr(ClientType::EarlyHmi), "EHMI");
    EXPECT_EQ(clientTypeToStr(ClientType::CameraDaemon), "CAMERADAEMON");
    EXPECT_EQ(clientTypeToStr(ClientType::UnknownType), "Unknown");
}

TEST(ClientTypeTest, clientTypeToStr_return_error)
{
    auto errorClientType1 = static_cast<ClientType>(-1);
    auto errorClientType2 = static_cast<ClientType>(255);

    EXPECT_EQ(clientTypeToStr(errorClientType1), "Unknown");
    EXPECT_EQ(clientTypeToStr(errorClientType2), "Unknown");
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
