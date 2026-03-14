/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeRequestData.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ChangeRequestDataTest : public ::testing::Test {
public:
    ChangeRequestDataTest()
        : mChangeRequestData{1, {0x07, 0x09, 0x11}, 1, 2}
        , mChangeRequestDataDifferentClientId{2, {0x07, 0x09, 0x11}, 1, 2}
        , mChangeRequestDataDifferentData{1, {0x08, 0x09, 0x11}, 1, 2}
        , mChangeRequestDataDifferentRequestId{1, {0x07, 0x09, 0x11}, 2, 2}
        , mChangeRequestDataDifferentSignalId{1, {0x07, 0x09, 0x11}, 1, 3}
    {
    }

    const ChangeRequestData mChangeRequestData;
    const ChangeRequestData mChangeRequestDataDifferentClientId;
    const ChangeRequestData mChangeRequestDataDifferentData;
    const ChangeRequestData mChangeRequestDataDifferentRequestId;
    const ChangeRequestData mChangeRequestDataDifferentSignalId;
};

TEST_F(ChangeRequestDataTest, ChangeRequestData_objects_are_equal_if_All_Fields_are_equal)
{
    ASSERT_TRUE(mChangeRequestData == mChangeRequestData);
}

TEST_F(ChangeRequestDataTest, ChangeRequestData_objects_are_NOT_equal_if_ClientId_differs)
{
    ASSERT_FALSE(mChangeRequestData == mChangeRequestDataDifferentClientId);
}

TEST_F(ChangeRequestDataTest, ChangeRequestData_objects_are_NOT_equal_if_Data_differs)
{
    ASSERT_FALSE(mChangeRequestData == mChangeRequestDataDifferentData);
}

TEST_F(ChangeRequestDataTest, ChangeRequestData_objects_are_NOT_equal_if_RequestId_differs)
{
    ASSERT_FALSE(mChangeRequestData == mChangeRequestDataDifferentRequestId);
}

TEST_F(ChangeRequestDataTest, ChangeRequestData_objects_are_NOT_equal_if_SignalId_differs)
{
    ASSERT_FALSE(mChangeRequestData == mChangeRequestDataDifferentSignalId);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
