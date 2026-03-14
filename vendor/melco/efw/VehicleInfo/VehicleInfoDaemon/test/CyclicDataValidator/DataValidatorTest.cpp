/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DataValidator.h"

#include <SignalNameConverter.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::Test;

class DataValidatorTest : public Test {
protected:
    ~DataValidatorTest();

    const std::string mParamName1{"SomeParamName1"};
    const std::string mParamName2{"SomeParamName2"};
    const std::string mParamName3{"SomeParamName3"};

    const FrameParamConfig mFrameParamConfig1{mParamName1, 0, 0, 0.0, 0.0, ByteOrder::BigEndian};
    const FrameParamConfig mFrameParamConfig2{mParamName2, 0, 0, 0.0, 0.0, ByteOrder::BigEndian};
    const FrameParamConfig mFrameParamConfig3{mParamName3, 0, 0, 0.0, 0.0, ByteOrder::BigEndian};

    const std::string mCanChannelName{"FB8"};
    const std::string mFrameName{"Frame_ABCD"};

    const std::list<FrameParamConfig> mFrame1ListParams{mFrameParamConfig1, mFrameParamConfig2};
    const CyclicDataFrame mFrame{mFrameName, mFrame1ListParams, 0, 0, mCanChannelName};

    const std::string mUniqueSignalName1{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mParamName1)};
    const std::string mUniqueSignalName2{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mParamName2)};
    const std::string mUniqueSignalName3{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mParamName3)};

    DataValidator mDataValidator;
};

DataValidatorTest::~DataValidatorTest() {}

TEST_F(DataValidatorTest, trigger_all_destructors_for_different_memory_types)
{
    auto dataValidator{std::make_unique<DataValidator>()};
}

TEST_F(DataValidatorTest, isParamValid_must_return_false_if_internal_maps_is_empty)
{
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName1));
}

TEST_F(DataValidatorTest, isParamValid_must_return_false_if_param_name_absent_in_internal_map)
{
    mDataValidator.setFrameValid(mFrame);
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName3));
}

TEST_F(DataValidatorTest, isParamValid_must_return_false_if_cyclic_data_frame_mark_as_invalid)
{
    mDataValidator.setFrameInvalid(mFrame);
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName1));
}

TEST_F(DataValidatorTest, isParamValid_must_return_true_if_cyclic_data_frame_mark_as_valid)
{
    mDataValidator.setFrameValid(mFrame);
    ASSERT_TRUE(mDataValidator.isParamValid(mUniqueSignalName1));
}

TEST_F(DataValidatorTest,
       isParamValid_must_return_different_result_if_cyclic_data_frame_mark_as_valid_then_invalid)
{
    mDataValidator.setFrameValid(mFrame);
    ASSERT_TRUE(mDataValidator.isParamValid(mUniqueSignalName1));

    mDataValidator.setFrameInvalid(mFrame);
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName1));
}

TEST_F(DataValidatorTest,
       isParamValid_must_return_different_result_if_cyclic_data_frame_mark_as_invalid_then_valid)
{
    mDataValidator.setFrameInvalid(mFrame);
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName1));

    mDataValidator.setFrameValid(mFrame);
    ASSERT_TRUE(mDataValidator.isParamValid(mUniqueSignalName1));
}

TEST_F(DataValidatorTest,
       isParamValid_must_return_same_result_if_cyclic_data_frame_mark_as_invalid_then_invalid)
{
    mDataValidator.setFrameInvalid(mFrame);
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName1));

    mDataValidator.setFrameInvalid(mFrame);
    ASSERT_FALSE(mDataValidator.isParamValid(mUniqueSignalName1));
}

TEST_F(DataValidatorTest,
       isParamValid_must_return_same_result_if_cyclic_data_frame_mark_as_valid_then_valid)
{
    mDataValidator.setFrameValid(mFrame);
    ASSERT_TRUE(mDataValidator.isParamValid(mUniqueSignalName1));

    mDataValidator.setFrameValid(mFrame);
    ASSERT_TRUE(mDataValidator.isParamValid(mUniqueSignalName1));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
