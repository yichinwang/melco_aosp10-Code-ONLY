/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMWrapper/CameraConfigListWrapper.h"
#include "EngineeringMode/EMConfiguration/MockICameraConfig.h"
#include "EngineeringMode/EMConfiguration/MockICameraConfigList.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMConfigSelectedListener.h"
#include "EngineeringMode/EMWrapper/MockCameraConfigWrapper.h"
#include "EngineeringMode/EMWrapper/MockIEMWrapperConfigFactory.h"

#include <gtest/gtest.h>

using android::binder::Status;
using ::testing::_;
using ::testing::Ref;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraConfigListWrapperTest : public ::testing::Test {
protected:
    MockIEMConfigSelectedListener mConfigSelectedListener;
    MockIEMWrapperConfigFactory mWrapperConfigFactory;
};

TEST_F(CameraConfigListWrapperTest, constructor_failed_test)
{
    EXPECT_CALL(mWrapperConfigFactory, createCameraConfig(_, _)).Times(0);

    CameraConfigListWrapper cclWrapper{nullptr, mConfigSelectedListener, mWrapperConfigFactory};

    // impossible value
    int32_t size = -1;

    ASSERT_EQ(cclWrapper.getSize(&size), Status::ok());

    EXPECT_EQ(size, 0);
}

TEST_F(CameraConfigListWrapperTest, constructor_empty_camera_model)
{
    const std::shared_ptr<ICameraConfig> cameraConfig;
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    EXPECT_CALL(*cameraConfigList, getSize()).WillRepeatedly(Return(1));

    EXPECT_CALL(*cameraConfigList, getItem(0)).WillOnce(Return(cameraConfig));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};
    // impossible value
    int32_t size = -1;

    ASSERT_EQ(cclWrapper.getSize(&size), Status::ok());

    EXPECT_EQ(size, 0);
}

TEST_F(CameraConfigListWrapperTest, getSize_empty_list_test)
{
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    EXPECT_CALL(*cameraConfigList, getSize()).WillOnce(Return(0));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    // impossible value
    int32_t size = -1;

    ASSERT_EQ(cclWrapper.getSize(&size), Status::ok());

    // empty list
    EXPECT_EQ(size, 0);
}

TEST_F(CameraConfigListWrapperTest, getSize_aidl_nullptr_test)
{
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    // Return(0) because of empty list
    EXPECT_CALL(*cameraConfigList, getSize()).WillOnce(Return(0));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    EXPECT_EQ(cclWrapper.getSize(nullptr),
              Status::fromExceptionCode(Status::Exception::EX_ILLEGAL_ARGUMENT));
}

TEST_F(CameraConfigListWrapperTest, getSize_valid_test)
{
    const std::shared_ptr<ICameraConfig> cameraConfig = std::make_shared<MockICameraConfig>();
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    // Return(1) because of only one item in the list
    EXPECT_CALL(*cameraConfigList, getSize()).WillRepeatedly(Return(1));

    EXPECT_CALL(*cameraConfigList, getItem(0)).WillOnce(Return(cameraConfig));

    EXPECT_CALL(mWrapperConfigFactory,
                createCameraConfig(cameraConfig, Ref(mConfigSelectedListener)));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    // impossible value
    int32_t size = -1;

    ASSERT_EQ(cclWrapper.getSize(&size), Status::ok());

    // number of items in the list
    EXPECT_EQ(size, 1);
}

TEST_F(CameraConfigListWrapperTest, reset_test)
{
    const std::shared_ptr<ICameraConfig> cameraConfig = std::make_shared<MockICameraConfig>();
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    android::sp<MockCameraConfigWrapper> interfaceWrapper(new MockCameraConfigWrapper);

    // Return(1) because of only one item in the list
    EXPECT_CALL(*cameraConfigList, getSize()).WillRepeatedly(Return(1));

    EXPECT_CALL(*cameraConfigList, getItem(0)).WillOnce(Return(cameraConfig));

    EXPECT_CALL(mWrapperConfigFactory,
                createCameraConfig(cameraConfig, Ref(mConfigSelectedListener)))
        .WillOnce(Return(interfaceWrapper));

    EXPECT_CALL(*interfaceWrapper, reset());

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    cclWrapper.reset();
}

TEST_F(CameraConfigListWrapperTest, get_item_empty_list_test)
{
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    // Return(0) because of empty list
    EXPECT_CALL(*cameraConfigList, getSize()).WillOnce(Return(0));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    android::sp<IEMCameraConfig> aidl_return;

    EXPECT_EQ(cclWrapper.getItem(0, &aidl_return),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(CameraConfigListWrapperTest, get_item_aidl_nullptr_test)
{
    const std::shared_ptr<ICameraConfig> cameraConfig = std::make_shared<MockICameraConfig>();
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    android::sp<MockCameraConfigWrapper> interfaceWrapper(new MockCameraConfigWrapper);

    EXPECT_CALL(*cameraConfigList, getSize()).WillRepeatedly(Return(1));

    EXPECT_CALL(*cameraConfigList, getItem(0)).WillOnce(Return(cameraConfig));

    EXPECT_CALL(mWrapperConfigFactory,
                createCameraConfig(cameraConfig, Ref(mConfigSelectedListener)))
        .WillRepeatedly(Return(interfaceWrapper));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    EXPECT_EQ(cclWrapper.getItem(0, nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(CameraConfigListWrapperTest, get_item_valid_test)
{
    const std::shared_ptr<ICameraConfig> cameraConfig = std::make_shared<MockICameraConfig>();
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    android::sp<MockCameraConfigWrapper> interfaceWrapper(new MockCameraConfigWrapper);

    // Return(1) because of only one item in the list
    EXPECT_CALL(*cameraConfigList, getSize()).WillRepeatedly(Return(1));

    EXPECT_CALL(*cameraConfigList, getItem(0)).WillOnce(Return(cameraConfig));

    EXPECT_CALL(mWrapperConfigFactory,
                createCameraConfig(cameraConfig, Ref(mConfigSelectedListener)))
        .WillOnce(Return(interfaceWrapper));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    android::sp<IEMCameraConfig> aidl_return;

    EXPECT_EQ(cclWrapper.getItem(0, &aidl_return), Status::ok());
    EXPECT_EQ(aidl_return, interfaceWrapper);
}

TEST_F(CameraConfigListWrapperTest, get_item_out_of_the_list_range_test)
{
    const std::shared_ptr<ICameraConfig> cameraConfig = std::make_shared<MockICameraConfig>();
    const std::shared_ptr<MockICameraConfigList> cameraConfigList =
        std::make_shared<MockICameraConfigList>();

    android::sp<MockCameraConfigWrapper> interfaceWrapper(new MockCameraConfigWrapper);

    // Return(1) because of only one item in the list
    EXPECT_CALL(*cameraConfigList, getSize()).WillRepeatedly(Return(1));

    EXPECT_CALL(*cameraConfigList, getItem(0)).WillOnce(Return(cameraConfig));

    EXPECT_CALL(mWrapperConfigFactory,
                createCameraConfig(cameraConfig, Ref(mConfigSelectedListener)))
        .WillOnce(Return(interfaceWrapper));

    CameraConfigListWrapper cclWrapper{cameraConfigList, mConfigSelectedListener,
                                       mWrapperConfigFactory};

    android::sp<IEMCameraConfig> aidl_return;

    // getItem(1) - get item out of the list range
    EXPECT_EQ(cclWrapper.getItem(1, &aidl_return),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
