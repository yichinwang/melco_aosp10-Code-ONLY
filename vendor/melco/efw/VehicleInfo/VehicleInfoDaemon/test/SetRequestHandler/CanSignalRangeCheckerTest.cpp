/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeChecker.h"

#include "MockICanChangeProcessor.h"
#include "MockICanSignalConfigProvider.h"
#include "MockICanSignalRangeCheckerTypeBased.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using common::ParamType;
using common::SetRequest;
using common::SetResponseStatus;
using ::testing::_;
using ::testing::Return;
using ::testing::StrictMock;

MATCHER_P(SetRequestEqual, sr, "")
{
    return arg.mRequestId == sr.mRequestId && arg.mKey == sr.mKey && arg.mValue == sr.mValue;
}

MATCHER_P(CanSignalConfigEqual, cs, "")
{
    auto diff = arg.mFactor - cs.mFactor;
    bool factorComp = (diff < std::numeric_limits<float>::epsilon() &&
                       diff < std::numeric_limits<float>::epsilon());

    diff = arg.mMinValidValue - cs.mMinValidValue;
    bool minComp = (diff < std::numeric_limits<float>::epsilon() &&
                    diff < std::numeric_limits<float>::epsilon());

    diff = arg.mMaxValidValue - cs.mMaxValidValue;
    bool maxComp = (diff < std::numeric_limits<float>::epsilon() &&
                    diff < std::numeric_limits<float>::epsilon());

    return (arg.mSignalName == cs.mSignalName && arg.mSignalId == cs.mSignalId &&
            arg.mSize == cs.mSize && arg.mFrameId == cs.mFrameId && arg.mOffset == cs.mOffset &&
            factorComp && minComp && maxComp);
}

class CanSignalRangeCheckerTest : public ::testing::Test {
protected:
    CanSignalRangeCheckerTest()
        : intChecker{std::make_unique<StrictMock<MockICanSignalRangeCheckerTypeBased>>()}
        , rawIntChecker{intChecker.get()}
        , floatChecker{std::make_unique<StrictMock<MockICanSignalRangeCheckerTypeBased>>()}
        , rawFloatChecker{floatChecker.get()}
        , rawChecker{std::make_unique<StrictMock<MockICanSignalRangeCheckerTypeBased>>()}
        , rawRawChecker{rawChecker.get()}
        , mCanSignalRangeCheckers{makeMap()}
        , mCanSignalConfig{"", 1, 1, 1, 1, 1.1f, 1.2, 1.3, "", ""}
        , mCanSignalRangeChecker{mMockCanChangeProcessor, mCanSignalRangeCheckers,
                                 mCanSignalConfigsMap}
    {
    }

    ~CanSignalRangeCheckerTest() override;

    StrictMock<MockICanChangeProcessor> mMockCanChangeProcessor;

    // create map with checkers
    std::unordered_map<common::ParamType, std::unique_ptr<ICanSignalRangeCheckerTypeBased>>
    makeMap();

    // checkers
    std::unique_ptr<StrictMock<MockICanSignalRangeCheckerTypeBased>> intChecker;
    MockICanSignalRangeCheckerTypeBased* rawIntChecker;

    std::unique_ptr<StrictMock<MockICanSignalRangeCheckerTypeBased>> floatChecker;
    MockICanSignalRangeCheckerTypeBased* rawFloatChecker;

    std::unique_ptr<StrictMock<MockICanSignalRangeCheckerTypeBased>> rawChecker;
    MockICanSignalRangeCheckerTypeBased* rawRawChecker;

    std::unordered_map<common::ParamType, std::unique_ptr<ICanSignalRangeCheckerTypeBased>>
        mCanSignalRangeCheckers;

    // canSignalConfigs values
    CanSignalConfig mCanSignalConfig;
    std::unordered_map<std::string, CanSignalConfig> mCanSignalConfigsMap{
        {"Key", mCanSignalConfig}};

    // object for testing
    CanSignalRangeChecker mCanSignalRangeChecker;
};

std::unordered_map<common::ParamType, std::unique_ptr<ICanSignalRangeCheckerTypeBased>>
CanSignalRangeCheckerTest::makeMap()
{
    std::unordered_map<common::ParamType, std::unique_ptr<ICanSignalRangeCheckerTypeBased>>
        mCanSignalRangeCheckers;
    mCanSignalRangeCheckers.emplace(ParamType::TYPE_INT, std::move(intChecker));
    mCanSignalRangeCheckers.emplace(ParamType::TYPE_FLOAT, std::move(floatChecker));
    mCanSignalRangeCheckers.emplace(ParamType::TYPE_RAW, std::move(rawChecker));

    return mCanSignalRangeCheckers;
}

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CanSignalRangeCheckerTest::~CanSignalRangeCheckerTest() {}

TEST_F(CanSignalRangeCheckerTest, trigger_all_destructors_for_different_memory_types)
{
    auto canSignalRangeChecker{std::make_unique<CanSignalRangeChecker>(
        mMockCanChangeProcessor, mCanSignalRangeCheckers, mCanSignalConfigsMap)};
}

/**
 * This test verifies that on process() method does not call any methods and returns "KEY_NOT_FOUND"
 * status if key from SetRequest is not present in the map with canSignalConfigs
 */
TEST_F(CanSignalRangeCheckerTest,
       must_return_KEY_NOT_FOUND_status_if_key_is_not_in_canSignalConfigs)
{
    const SetRequest request{0, "other_key", std::vector<uint8_t>{}};
    EXPECT_EQ(SetResponseStatus::KEY_NOT_FOUND, mCanSignalRangeChecker.process(0, request));
}

TEST_F(CanSignalRangeCheckerTest, must_return_OUT_OF_RANGE_if_checker_for_received_type_is_abcent)
{
    const SetRequest request{0, "Key", std::vector<uint8_t>{}, static_cast<ParamType>(10)};
    EXPECT_EQ(SetResponseStatus::OUT_OF_RANGE, mCanSignalRangeChecker.process(0, request));
}

TEST_F(CanSignalRangeCheckerTest, must_return_OUT_OF_RANGE_if_validate_method_returns_false)
{
    const SetRequest request{0, "Key", std::vector<uint8_t>{}, ParamType::TYPE_INT};
    EXPECT_CALL(*rawIntChecker,
                validate(SetRequestEqual(request), CanSignalConfigEqual(mCanSignalConfig)))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockCanChangeProcessor, process(_, _)).Times(0);
    EXPECT_EQ(SetResponseStatus::OUT_OF_RANGE, mCanSignalRangeChecker.process(0, request));
}

/**
 * This test verifies, that process() method returns correct status is config and checker were
 * found and range validation was success
 */
TEST_F(CanSignalRangeCheckerTest,
       must_return_status_from_process_method_if_all_condition_were_complited)
{
    const int clientId = 1;
    const SetRequest request{0, "Key", std::vector<uint8_t>{}, ParamType::TYPE_INT};
    EXPECT_CALL(*rawIntChecker,
                validate(SetRequestEqual(request), CanSignalConfigEqual(mCanSignalConfig)))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockCanChangeProcessor, process(clientId, SetRequestEqual(request)))
        .Times(1)
        .WillOnce(Return(SetResponseStatus::OK));
    EXPECT_EQ(SetResponseStatus::OK, mCanSignalRangeChecker.process(clientId, request));
}

TEST_F(CanSignalRangeCheckerTest, must_call_correct_checker_for_float_param)
{
    const int clientId = 1;
    const SetRequest request{0, "Key", std::vector<uint8_t>{}, ParamType::TYPE_FLOAT};
    EXPECT_CALL(*rawFloatChecker,
                validate(SetRequestEqual(request), CanSignalConfigEqual(mCanSignalConfig)))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockCanChangeProcessor, process(clientId, SetRequestEqual(request))).Times(1);

    mCanSignalRangeChecker.process(clientId, request);
}

TEST_F(CanSignalRangeCheckerTest, must_call_correct_checker_for_raw_param)
{
    const int clientId = 1;
    const SetRequest request{0, "Key", std::vector<uint8_t>{}, ParamType::TYPE_RAW};
    EXPECT_CALL(*rawRawChecker,
                validate(SetRequestEqual(request), CanSignalConfigEqual(mCanSignalConfig)))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockCanChangeProcessor, process(clientId, SetRequestEqual(request))).Times(1);

    mCanSignalRangeChecker.process(clientId, request);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
