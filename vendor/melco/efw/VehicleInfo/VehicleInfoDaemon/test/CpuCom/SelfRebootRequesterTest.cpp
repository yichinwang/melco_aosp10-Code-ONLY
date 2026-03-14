/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SelfRebootRequester.h"
#include "MockICpuCom.h"

#include <CpuCommand.h>

#include <gtest/gtest.h>

#include <memory>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::Test;

class SelfRebootRequesterTest : public Test {
public:
    SelfRebootRequesterTest()
        : mMockICpuCom{std::make_shared<MockICpuCom>()}
        , mainStatusChangeNotification{0x85, 0x8F}
        , mData{10, 0, 1}
        , mSelfRebootRequester{mMockICpuCom}
    {
    }

protected:
    std::shared_ptr<MockICpuCom> mMockICpuCom;
    const common::CpuCommand mainStatusChangeNotification;
    const std::vector<uint8_t> mData;
    SelfRebootRequester mSelfRebootRequester;
};

TEST_F(SelfRebootRequesterTest, trigger_all_destructors_for_different_memory_types)
{
    auto selfRebootRequester{std::make_unique<SelfRebootRequester>(mMockICpuCom)};
}

TEST_F(SelfRebootRequesterTest, request_self_reboot_main_flow)
{
    auto ptr = mMockICpuCom.get();
    EXPECT_CALL(*ptr, send(mainStatusChangeNotification, mData)).Times(1);

    mSelfRebootRequester.requestSelfReboot();
}

TEST_F(SelfRebootRequesterTest, request_self_reboot_with_null_cpucom)
{
    SelfRebootRequester selfRebootRequester{nullptr};
    selfRebootRequester.requestSelfReboot();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
