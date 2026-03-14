/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IVehicleInfoClient.h"
#include "SocketMock.h"
#include "VehicleInfoClient.h"

#include <memory>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using ::testing::NiceMock;

TEST(IVehicleInfoClientTest, create_method_must_return_correct_client)
{
    std::unique_ptr<NiceMock<SocketMock>> socketPtr = std::make_unique<NiceMock<SocketMock>>();
    VehicleInfoClient client{std::move(socketPtr)};
    EXPECT_NE(nullptr, client.create());
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
