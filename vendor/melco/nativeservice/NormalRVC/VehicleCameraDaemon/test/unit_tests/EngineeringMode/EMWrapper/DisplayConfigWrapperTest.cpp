/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMWrapper/DisplayConfigWrapper.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayConfig.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMConfigSelectedListener.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMDisplayControl.h"

#include <utils/StrongPointer.h>

#include <gtest/gtest.h>

using android::binder::Status;
using testing::_;
using testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class DisplayConfigWrapperTest : public testing::Test {
protected:
    MockIEMConfigSelectedListener mEMConfigSelectedListener;

    android::sp<MockIDisplayConfig> mDisplayConfig;
};

TEST_F(DisplayConfigWrapperTest, getDisplayResolutionWidth_empty_aidl_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionWidth(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(DisplayConfigWrapperTest, getDisplayResolutionWidth_empty_display_config_test)
{
    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    int32_t width{0};
    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionWidth(&width),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(DisplayConfigWrapperTest, getDisplayResolutionWidth_valid_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    EXPECT_CALL(*mDisplayConfig, getDisplayResolutionWidth()).WillOnce(Return(5));

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    int32_t width{0};
    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionWidth(&width), Status::ok());
    EXPECT_EQ(width, 5);
}

TEST_F(DisplayConfigWrapperTest, getDisplayResolutionHeight_empty_aidl_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionHeight(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(DisplayConfigWrapperTest, getDisplayResolutionHeight_empty_display_config_test)
{
    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    int32_t height{0};
    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionHeight(&height),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(DisplayConfigWrapperTest, getDisplayResolutionHeight_valid_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    EXPECT_CALL(*mDisplayConfig, getDisplayResolutionHeight()).WillOnce(Return(5));

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    int32_t height{0};
    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionHeight(&height), Status::ok());
    EXPECT_EQ(height, 5);
}

TEST_F(DisplayConfigWrapperTest, select_empty_aidl_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    EXPECT_EQ(mDisplayConfigWrapper.select(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(DisplayConfigWrapperTest, select_empty_display_config_test)
{
    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    android::sp<IEMDisplayControl> displayControl;
    EXPECT_EQ(mDisplayConfigWrapper.select(&displayControl),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(DisplayConfigWrapperTest, select_empty_display_control_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    EXPECT_CALL(mEMConfigSelectedListener, onDisplayConfigSelected(_)).WillOnce(Return(nullptr));

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    android::sp<IEMDisplayControl> displayControl;
    EXPECT_EQ(mDisplayConfigWrapper.select(&displayControl), Status::ok());
    EXPECT_EQ(displayControl, nullptr);
}

TEST_F(DisplayConfigWrapperTest, select_valid_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    android::sp<IEMDisplayControl> displayControl{new MockIEMDisplayControl()};
    auto tmp = displayControl;

    EXPECT_CALL(mEMConfigSelectedListener, onDisplayConfigSelected(_))
        .WillOnce(Return(displayControl));

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);

    EXPECT_EQ(mDisplayConfigWrapper.select(&displayControl), Status::ok());
    EXPECT_EQ(displayControl, tmp);
}

TEST_F(DisplayConfigWrapperTest, reset_test)
{
    mDisplayConfig = new MockIDisplayConfig();

    DisplayConfigWrapper mDisplayConfigWrapper(mDisplayConfig, mEMConfigSelectedListener);
    mDisplayConfigWrapper.reset();

    int32_t height{0};
    EXPECT_EQ(mDisplayConfigWrapper.getDisplayResolutionHeight(&height),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
