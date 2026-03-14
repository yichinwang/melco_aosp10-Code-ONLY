/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockICanSignalConfigProvider.h"
#include "MockIChangeRequestStorage.h"
#include "MockIChangeSignalBuilder.h"
#include <CanChangeProcessor.h>
#include <ChangeSignalBuilder.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class CanChangeProcessorTest : public Test {
protected:
    // moks
    MockIChangeSignalBuilder mMockIChangeSignalBuilder;
    MockIChangeRequestStorage mMockIChangeRequestStorage;
    MockICanSignalConfigProvider mMockICanSignalConfigProvider;

    // vars for mocks
    int mGivenRequestId = 1;
    int mGivenClientId = 3;
    uint16_t mGivenSignalId = 7;
    int mGivenFrameId = 9;
    int mGivenOffset = 0;
    float mGivenFactor = 1;
    double mGivenMax = 10.0;
    double mGivenMin = 1.1;

    std::vector<uint8_t> mGivenData{1, 3, 7};
    common::ParamType mParamType = common::ParamType::TYPE_RAW;

    int mGivenDataSizeInBits = static_cast<int>(mGivenData.size() * 8);
    std::vector<uint8_t> mGivenChangeSignalData{15, 31, 1, 3, 7};

    std::string mGivenKey = "Key";
    std::string mGivenInvalidKey = "InvalidKey";

    common::SetRequest mGivenSetRequest{mGivenRequestId, mGivenKey, mGivenData, mParamType};
    ChangeRequestData mGivenChangeRequestData{mGivenClientId, mGivenChangeSignalData,
                                              mGivenRequestId, mGivenSignalId};

    std::unordered_map<std::string, CanSignalConfig> mGivenMapConfig;

    // tested object
    std::unique_ptr<CanChangeProcessor> mCanChangeProcessor;

    CanChangeProcessorTest()
    {
        // prepeare map for tested object
        CanSignalConfig givenCanSignalConfig{"",
                                             mGivenSignalId,
                                             mGivenDataSizeInBits,
                                             mGivenFrameId,
                                             mGivenOffset,
                                             mGivenFactor,
                                             mGivenMin,
                                             mGivenMax,
                                             "",
                                             ""};
        mGivenMapConfig.emplace(mGivenKey, givenCanSignalConfig);

        // mock call in tested object constructor
        EXPECT_CALL(mMockICanSignalConfigProvider, getCanSignalConfig())
            .WillOnce(ReturnRef(mGivenMapConfig));

        // make object with mocked call
        mCanChangeProcessor = std::make_unique<CanChangeProcessor>(CanChangeProcessor(
            mMockIChangeSignalBuilder, mMockIChangeRequestStorage, mMockICanSignalConfigProvider));
    }

    ~CanChangeProcessorTest() override;
};

CanChangeProcessorTest::~CanChangeProcessorTest() {}

TEST_F(CanChangeProcessorTest, process)
{
    EXPECT_CALL(mMockIChangeSignalBuilder, build(mGivenData, mGivenSignalId))
        .WillOnce(Return(mGivenChangeSignalData));
    EXPECT_CALL(mMockIChangeRequestStorage, add(mGivenChangeRequestData));

    EXPECT_EQ(mCanChangeProcessor->process(mGivenClientId, mGivenSetRequest),
              common::SetResponseStatus::OK);
}

TEST_F(CanChangeProcessorTest, KEY_NOT_FOUND)
{
    common::SetRequest givenSetRequest{mGivenRequestId, mGivenInvalidKey, mGivenData,
                                       mParamType};  // invalid key

    EXPECT_CALL(mMockIChangeSignalBuilder, build(_, _)).Times(0);
    EXPECT_CALL(mMockIChangeRequestStorage, add(_)).Times(0);

    EXPECT_EQ(mCanChangeProcessor->process(mGivenClientId, givenSetRequest),
              common::SetResponseStatus::KEY_NOT_FOUND);
}

TEST_F(CanChangeProcessorTest, INVALID_DATA_SIZE)
{
    // data with a mismatched CanSignalConfig data size
    std::vector<uint8_t> gievenDataWithInvalidSize(mGivenData.size() * 2, 255);

    common::SetRequest givenSetRequest{mGivenRequestId, mGivenKey, gievenDataWithInvalidSize,
                                       mParamType};
    EXPECT_CALL(mMockIChangeSignalBuilder, build(_, _)).Times(0);
    EXPECT_CALL(mMockIChangeRequestStorage, add(_)).Times(0);

    EXPECT_EQ(mCanChangeProcessor->process(mGivenClientId, givenSetRequest),
              common::SetResponseStatus::INVALID_DATA_SIZE);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
