/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadDiagnosisInformationController.h"

#include "MockAvnuCountersHandler.h"
#include "MockAvnuCountersReceiver.h"
#include "MockFileDataReader.h"
#include "MockLoggingConfig.h"
#include <mock/mock_IPeriodicTaskExecutor.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

class ReadDiagnosisInformationControllerTest : public Test {
public:
    ReadDiagnosisInformationControllerTest()
        : mMockAvnuCountersReceiver{std::make_shared<NiceMock<MockAvnuCountersReceiver>>()}
        , mReadDiagnosisInformationController{mMockPeriodicTaskExecutor, mMockAvnuCountersHandler,
                                              mMockAvnuCountersReceiver, mMockFileDataReader,
                                              mMockLoggingConfig}
    {
    }

protected:
    NiceMock<common::mock_IPeriodicTaskExecutor> mMockPeriodicTaskExecutor;
    NiceMock<MockAvnuCountersHandler> mMockAvnuCountersHandler;
    NiceMock<MockFileDataReader> mMockFileDataReader;
    std::shared_ptr<NiceMock<MockAvnuCountersReceiver>> mMockAvnuCountersReceiver;
    NiceMock<MockLoggingConfig> mMockLoggingConfig;
    ReadDiagnosisInformationController mReadDiagnosisInformationController;
};

TEST_F(ReadDiagnosisInformationControllerTest, start)
{
    using namespace std::chrono_literals;
    constexpr std::chrono::nanoseconds readDiagnosisPeriod = 5000ms;

    EXPECT_CALL(mMockPeriodicTaskExecutor, submitWithFixedDelay(_, _, readDiagnosisPeriod))
        .Times(1);

    mReadDiagnosisInformationController.start();
}

TEST_F(ReadDiagnosisInformationControllerTest, stop)
{
    EXPECT_CALL(mMockPeriodicTaskExecutor, stop()).Times(1);

    mReadDiagnosisInformationController.stop();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
