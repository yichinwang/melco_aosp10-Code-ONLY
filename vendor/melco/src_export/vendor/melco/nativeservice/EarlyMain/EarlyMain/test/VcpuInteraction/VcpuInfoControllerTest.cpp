/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuInfoController.h"

#include "IEventReceiverMock.h"
#include "ISysfsNodeValueCheckerMock.h"
#include <ISysfsNodeMock.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::SaveArg;
using ::testing::Test;

class VcpuInfoControllerTest : public Test {
public:
    VcpuInfoControllerTest()
        : mShiftPositionNodeMock{std::make_shared<NiceMock<ISysfsNodeMock>>()}
        , mUserStatusNodeMock{std::make_shared<NiceMock<ISysfsNodeMock>>()}
        , mVcpuInfoController{mEventReceiverMock, mShiftPositionNodeMock, mUserStatusNodeMock,
                              mSysfsNodeValueCheckerMock}
    {
    }

    NiceMock<IEventReceiverMock> mEventReceiverMock;
    std::shared_ptr<NiceMock<ISysfsNodeMock>> mShiftPositionNodeMock;
    std::shared_ptr<NiceMock<ISysfsNodeMock>> mUserStatusNodeMock;
    NiceMock<ISysfsNodeValueCheckerMock> mSysfsNodeValueCheckerMock;

    VcpuInfoController mVcpuInfoController;
};

TEST_F(VcpuInfoControllerTest, trigger_all_destructors)
{
    auto vcpuInfoController{
        std::make_unique<VcpuInfoController>(mEventReceiverMock, mShiftPositionNodeMock,
                                             mUserStatusNodeMock, mSysfsNodeValueCheckerMock)};
}

TEST_F(VcpuInfoControllerTest, must_subscribe_to_correct_nodes_in_start_method)
{
    std::shared_ptr<ISysfsNode> ptr1;
    std::shared_ptr<ISysfsNode> ptr2;
    EXPECT_CALL(mSysfsNodeValueCheckerMock, subscribe(_, _))
        .WillOnce(SaveArg<0>(&ptr1))
        .WillOnce(SaveArg<0>(&ptr2));

    mVcpuInfoController.start();

    EXPECT_EQ(ptr1, mShiftPositionNodeMock);
    EXPECT_EQ(ptr2, mUserStatusNodeMock);
}

TEST_F(VcpuInfoControllerTest, must_call_start_from_sysfsNodeValueChecker_in_start_method)
{
    EXPECT_CALL(mSysfsNodeValueCheckerMock, start()).Times(1);

    mVcpuInfoController.start();
}

TEST_F(VcpuInfoControllerTest, must_call_unsubscribe_in_stopPollingVcpuNodes_method)
{
    EXPECT_CALL(mSysfsNodeValueCheckerMock, unsubscribe(_)).Times(2);

    mVcpuInfoController.stopPollingVcpuNodes();
}

TEST_F(VcpuInfoControllerTest, must_stop_SysfsNodeValueChecker_in_stop_method)
{
    EXPECT_CALL(mSysfsNodeValueCheckerMock, stop()).Times(1);

    mVcpuInfoController.stop();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
