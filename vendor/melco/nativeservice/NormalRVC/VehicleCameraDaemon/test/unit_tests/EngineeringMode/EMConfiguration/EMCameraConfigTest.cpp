/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <memory>

#include "EngineeringMode/EMConfiguration/EMCameraConfig.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayInfoList.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::make_shared;
using std::shared_ptr;
using std::string;

class EMCameraConfigTest : public ::testing::Test {
protected:
    EMCameraConfig dcc;

    static const string mName;
    static const int mCameraResolutionWidth;
    static const int mCameraResolutionHeight;

    shared_ptr<IDisplayInfoList> mDisplayInfoList = make_shared<MockIDisplayInfoList>();
};

const string EMCameraConfigTest::mName = "TestName";
const int EMCameraConfigTest::mCameraResolutionWidth = 1100;
const int EMCameraConfigTest::mCameraResolutionHeight = 1010;

TEST_F(EMCameraConfigTest, AccessDisplayInfoList)
{
    dcc.setDisplayInfoList(mDisplayInfoList);
    auto retDisplayInfoList = dcc.getDisplayInfoList();

    EXPECT_EQ(mDisplayInfoList, retDisplayInfoList.lock());
}

TEST_F(EMCameraConfigTest, AccessName)
{
    dcc.setName(mName);
    auto retName = dcc.getName();

    EXPECT_EQ(mName, retName);
}

TEST_F(EMCameraConfigTest, AccessCameraResolution)
{
    dcc.setCameraResolution(mCameraResolutionWidth, mCameraResolutionHeight);
    auto retCameraResolutionWidth = dcc.getCameraResolutionWidth();
    auto retCameraResolutionHeight = dcc.getCameraResolutionHeight();

    EXPECT_EQ(mCameraResolutionWidth, retCameraResolutionWidth);
    EXPECT_EQ(mCameraResolutionHeight, retCameraResolutionHeight);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
