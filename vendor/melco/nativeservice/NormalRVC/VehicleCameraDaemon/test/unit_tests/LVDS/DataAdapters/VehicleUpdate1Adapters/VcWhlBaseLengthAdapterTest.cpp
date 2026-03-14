/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/VcWhlBaseLengthAdapter.h"

#include "ConfigProvider/Config.h"
#include "ConfigProvider/MockIConfigProvider.h"
#include "ConfigProvider/MockIGearBoxTypeProvider.h"

#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::ERR_FAILED;
using common::ERR_SUCCESS;
using ::testing::_;
using testing::Return;
using testing::SetArgReferee;

class VcWhlBaseLengthAdapterTest : public ::testing::Test {
protected:
    MockIConfigProvider<Wheelbase> mWheelbase;
};

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_Length1)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(Wheelbase::TYPE_1));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::Length1);
}

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_Length2)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(Wheelbase::TYPE_2));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::Length2);
}

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_Length3)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(Wheelbase::TYPE_3));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::Length3);
}

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_Length4)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(Wheelbase::TYPE_4));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::Length4);
}

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_NotUsed)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(Wheelbase::INVALID));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::NotUsed);
}

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_with_UndefinedWheelbase)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(Wheelbase::UNDEFINED));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::NotUsed);
}

TEST_F(VcWhlBaseLengthAdapterTest, getVcWhlBaseLength_with_unreachableEnum)
{
    EXPECT_CALL(mWheelbase, receiveParameter()).WillOnce(Return(static_cast<Wheelbase>(100)));
    VcWhlBaseLengthAdapter mVcWhlBaseLengthAdapter{mWheelbase};
    ASSERT_EQ(mVcWhlBaseLengthAdapter.getVcWhlBaseLength(), EWhlBaseLength::NotUsed);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
