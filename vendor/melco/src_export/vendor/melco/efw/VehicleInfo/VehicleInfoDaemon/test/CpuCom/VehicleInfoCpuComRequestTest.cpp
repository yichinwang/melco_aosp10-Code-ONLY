/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstdint>
#include <list>
#include <memory>
#include <vector>

#include <gtest/gtest.h>

#include "MockICpuCom.h"
#include <CpuCommand.h>
#include <VehicleInfoCpuComRequest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class VehicleInfoCpuComRequestTest : public Test {
protected:
    std::list<int> givenConfig{1, 2, 3, 4, 5};
    std::shared_ptr<MockICpuCom> mMockICpuCom = std::shared_ptr<MockICpuCom>(new MockICpuCom());
};

TEST_F(VehicleInfoCpuComRequestTest, trigger_all_destructors_for_different_memory_types)
{
    auto vehicleInfoCpuComRequest{std::make_unique<VehicleInfoCpuComRequest>(mMockICpuCom)};
}

TEST_F(VehicleInfoCpuComRequestTest, vehicleInfoStateDataRequest)
{
    VehicleInfoCpuComRequest mVehicleInfoCpuComRequest(mMockICpuCom);

    EXPECT_CALL(*mMockICpuCom, send(A<const common::CpuCommand&>(), std::vector<uint8_t>()))
        .Times(1);
    mVehicleInfoCpuComRequest.vehicleInfoStateDataRequest();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
