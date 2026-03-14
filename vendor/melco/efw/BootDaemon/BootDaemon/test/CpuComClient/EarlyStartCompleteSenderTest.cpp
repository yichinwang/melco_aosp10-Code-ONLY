/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyStartCompleteSender.h"
#include "CpuCommands.h"
#include "MockCpuComClient.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using cpucom::v2::mock_ICpuCom;

using ::testing::StrictMock;
using ::testing::Test;

class EarlyStartCompleteSenderTest : public Test {
public:
    EarlyStartCompleteSenderTest()
        : mCpuComMock{std::make_shared<StrictMock<mock_ICpuCom>>()}
        , mEarlyStartCompleteSender{mCpuComMock}
    {
    }

protected:
    ~EarlyStartCompleteSenderTest();

    std::shared_ptr<StrictMock<mock_ICpuCom>> mCpuComMock;
    EarlyStartCompleteSender mEarlyStartCompleteSender;
};

EarlyStartCompleteSenderTest::~EarlyStartCompleteSenderTest() {}

TEST_F(EarlyStartCompleteSenderTest, trigger_all_destructors)
{
    auto earlyStartCompleteSender{std::make_unique<EarlyStartCompleteSender>(mCpuComMock)};
}

TEST_F(EarlyStartCompleteSenderTest, sendEarlyStartComplete)
{
    std::vector<uint8_t> data;

    EXPECT_CALL(*mCpuComMock, send(EARLY_START_COMPLETE_NOTIFICATION, data)).Times(1);

    mEarlyStartCompleteSender.sendEarlyStartComplete();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
