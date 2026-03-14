/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/CameraOptionsManager/CameraOptionsManager.h"
#include "AidlRelated/Mocks/MockICameraOptionsStatusListener.h"
#include "AidlRelated/Mocks/MockITrailerSettingsManager.h"
#include "AidlRelated/Mocks/MockITrailerViewListener.h"
#include "AndroidFakes/binder/Status.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/MockSubscriptionBase.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "ServiceProvider/CameraOptionsManager/MockICameraOptionsController.h"
#include "ServiceProvider/DisplayViewSynchronizer/MockIViewSynchronizer.h"
#include "ServiceProvider/MockICameraServiceActivator.h"
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::ElementsAre;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraOptionsManagerTest : public ::testing::Test {
public:
    CameraOptionsManagerTest()
        : mMockCameraOptionsStatusListener{new NiceMock<MockICameraOptionsStatusListener>()}
        , mCameraStatusListener{mMockCameraOptionsStatusListener}
        , mMockICameraOptionsStatusSubscription{new MockSubscriptionBase<
              ICameraOptionsStatusListener>(mDispatcher)}
        , mMockICameraOptionsController{new MockICameraOptionsController}
        , mMockIViewSynchronizer{new MockIViewSynchronizer}
        , mMockITrailerViewSubscription{new MockSubscriptionBase<ITrailerViewListener>(mDispatcher)}
        , mMockITrailerSettingsManager{new MockITrailerSettingsManager}
    {
    }

    void SetUp() override
    {
        ASSERT_NE(mDispatcher, nullptr);
        ASSERT_NE(mMockICameraOptionsStatusSubscription, nullptr);
        ASSERT_NE(mMockICameraOptionsController, nullptr);
        ASSERT_NE(mMockIViewSynchronizer, nullptr);
        ASSERT_NE(mMockITrailerViewSubscription, nullptr);
        ASSERT_NE(mMockITrailerSettingsManager, nullptr);

        mCameraOptionsManager = std::make_unique<CameraOptionsManager>(
            *mMockICameraOptionsStatusSubscription, mMockIOptionCamTypeProvider,
            mMockICameraServiceActivator, mMockICameraOptionsController);

        mCameraOptionsManager->setTrailerViewSubscription(mMockITrailerViewSubscription);
        mCameraOptionsManager->setTrailerSettingManager(mMockITrailerSettingsManager);
    }

protected:
    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};
    MockICameraOptionsStatusListener* mMockCameraOptionsStatusListener;
    android::sp<ICameraOptionsStatusListener> mCameraStatusListener;
    std::unique_ptr<MockSubscriptionBase<ICameraOptionsStatusListener>>
        mMockICameraOptionsStatusSubscription;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;
    MockICameraServiceActivator mMockICameraServiceActivator;
    std::shared_ptr<MockICameraOptionsController> mMockICameraOptionsController;
    std::shared_ptr<MockIViewSynchronizer> mMockIViewSynchronizer;
    std::shared_ptr<MockSubscriptionBase<ITrailerViewListener>> mMockITrailerViewSubscription;
    android::sp<ITrailerSettingsManager> mMockITrailerSettingsManager;

    std::vector<uint8_t> mVec_aidl_return;

    std::unique_ptr<CameraOptionsManager> mCameraOptionsManager;
};

TEST_F(CameraOptionsManagerTest, start_Successful)
{
    EXPECT_CALL(*mMockICameraOptionsController,
                start(static_cast<ECameraTarget>(ECameraTarget::OptionCam1),
                      ICameraOptionsManager::DEFAULT_VIEW))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));

    ASSERT_TRUE(mCameraOptionsManager
                    ->start(static_cast<int8_t>(ECameraTarget::OptionCam1),
                            ICameraOptionsManager::DEFAULT_VIEW)
                    .isOk());
}

TEST_F(CameraOptionsManagerTest, start_NotActivated)
{
    EXPECT_CALL(*mMockICameraOptionsController,
                start(static_cast<ECameraTarget>(ECameraTarget::OptionCam1),
                      ICameraOptionsManager::DEFAULT_VIEW))
        .Times(0);

    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));

    ASSERT_FALSE(mCameraOptionsManager
                     ->start(static_cast<int8_t>(ECameraTarget::OptionCam1),
                             ICameraOptionsManager::DEFAULT_VIEW)
                     .isOk());
}

TEST_F(CameraOptionsManagerTest, start_Failed_setTargetCamera_not_set)
{
    EXPECT_CALL(*mMockICameraOptionsController, start(_, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));

    ASSERT_FALSE(mCameraOptionsManager
                     ->start(static_cast<int8_t>(ECameraTarget::OptionCam1),
                             ICameraOptionsManager::DEFAULT_VIEW)
                     .isOk());
}

TEST_F(CameraOptionsManagerTest, start_CameraOptionsControllerIsNullptr)
{
    EXPECT_CALL(*mMockICameraOptionsController, start(_, _)).Times(0);
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));

    mMockICameraOptionsController.reset();
    ASSERT_TRUE(mCameraOptionsManager
                    ->start(static_cast<int8_t>(ECameraTarget::OptionCam1),
                            ICameraOptionsManager::DEFAULT_VIEW)
                    .isOk());
}

TEST_F(CameraOptionsManagerTest, start_Failed_NotValidSubCamera)
{
    EXPECT_CALL(*mMockICameraOptionsController, start(_, _)).Times(0);
    ASSERT_FALSE(mCameraOptionsManager
                     ->start(static_cast<int8_t>(ECameraTarget::MainCam),
                             ICameraOptionsManager::DEFAULT_VIEW)
                     .isOk());
}

TEST_F(CameraOptionsManagerTest, getCameraOptions)
{
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(
            std::vector<EOptionCamType>{EOptionCamType::OC_TRAILER, EOptionCamType::OC_AUX2}));

    mCameraOptionsManager->getCameraOptions(&mVec_aidl_return);
    ASSERT_THAT(mVec_aidl_return, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_TRAILER,
                                              CameraOptionsManager::OPTION_CAMTYPE_AUX2));
}

TEST_F(CameraOptionsManagerTest, getCameraOptions_EmptyCamTypeVector)
{
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{}));

    mCameraOptionsManager->getCameraOptions(&mVec_aidl_return);
    ASSERT_TRUE(mVec_aidl_return.empty());
}

TEST_F(CameraOptionsManagerTest, getCameraOptions_InvalidCamTypeVector)
{
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{static_cast<EOptionCamType>(8),
                                                           static_cast<EOptionCamType>(9)}));

    mCameraOptionsManager->getCameraOptions(&mVec_aidl_return);
    ASSERT_THAT(mVec_aidl_return, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_NONE,
                                              CameraOptionsManager::OPTION_CAMTYPE_NONE));
}

TEST_F(CameraOptionsManagerTest, getCameraOptions_PassNullptr)
{
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{}));

    mCameraOptionsManager->getCameraOptions(nullptr);
    ASSERT_TRUE(mVec_aidl_return.empty());
}

TEST_F(CameraOptionsManagerTest, addCameraOptionsStatusListener_Successful)
{
    auto listener = android::sp<ICameraOptionsStatusListener>(new MockICameraOptionsStatusListener);
    ASSERT_TRUE(mCameraOptionsManager->addCameraOptionsStatusListener(listener).isOk());
}

TEST_F(CameraOptionsManagerTest, addCameraOptionsStatusListener_Failed_ListenerIsNull)
{
    ASSERT_FALSE(mCameraOptionsManager
                     ->addCameraOptionsStatusListener(android::sp<ICameraOptionsStatusListener>())
                     .isOk());
}

TEST_F(CameraOptionsManagerTest, removeCameraOptionsStatusListener_Successful)
{
    auto listener = android::sp<ICameraOptionsStatusListener>(new MockICameraOptionsStatusListener);
    ASSERT_TRUE(mCameraOptionsManager->removeCameraOptionsStatusListener(listener).isOk());
}

TEST_F(CameraOptionsManagerTest, removeCameraOptionsStatusListener_Failed_ListenerIsNull)
{
    ASSERT_FALSE(
        mCameraOptionsManager
            ->removeCameraOptionsStatusListener(android::sp<ICameraOptionsStatusListener>())
            .isOk());
}

TEST_F(CameraOptionsManagerTest, addTrailerViewListener_Successful)
{
    auto listener = android::sp<ITrailerViewListener>(new MockITrailerViewListener);
    ASSERT_TRUE(mCameraOptionsManager->addTrailerViewListener(listener).isOk());
}

TEST_F(CameraOptionsManagerTest, addTrailerViewListener_Failed_ListenerIsNull)
{
    ASSERT_FALSE(
        mCameraOptionsManager->addTrailerViewListener(android::sp<ITrailerViewListener>()).isOk());
}

TEST_F(CameraOptionsManagerTest, addTrailerViewListener_Failed_TrailerViewSubscriptionIsNull)
{
    auto listener = android::sp<ITrailerViewListener>(new MockITrailerViewListener);
    mMockITrailerViewSubscription.reset();
    ASSERT_TRUE(mCameraOptionsManager->addTrailerViewListener(listener).isOk());
}

TEST_F(CameraOptionsManagerTest, removeTrailerViewListener_Successful)
{
    auto listener = android::sp<ITrailerViewListener>(new MockITrailerViewListener);
    ASSERT_TRUE(mCameraOptionsManager->removeTrailerViewListener(listener).isOk());
}

TEST_F(CameraOptionsManagerTest, removeTrailerViewListener_Failed_ListenerIsNull)
{
    ASSERT_FALSE(
        mCameraOptionsManager->removeTrailerViewListener(android::sp<ITrailerViewListener>())
            .isOk());
}

TEST_F(CameraOptionsManagerTest, removeTrailerViewListener_Failed_TrailerViewSubscriptionIsNull)
{
    auto listener = android::sp<ITrailerViewListener>(new MockITrailerViewListener);
    mMockITrailerViewSubscription.reset();
    ASSERT_TRUE(mCameraOptionsManager->removeTrailerViewListener(listener).isOk());
}

TEST_F(CameraOptionsManagerTest, getTrailerSettingsManager_Successful)
{
    auto manager = android::sp<ITrailerSettingsManager>();
    ASSERT_TRUE(mCameraOptionsManager->getTrailerSettingsManager(&manager).isOk());
}

TEST_F(CameraOptionsManagerTest, getTrailerSettingsManager_Failed_PassNullptr)
{
    ASSERT_FALSE(mCameraOptionsManager->getTrailerSettingsManager(nullptr).isOk());
}

TEST_F(CameraOptionsManagerTest, getTrailerSettingsManager_Failed_TrailerSettingsManagerIsNull)
{
    auto manager = android::sp<ITrailerSettingsManager>();
    mCameraOptionsManager->setTrailerSettingManager(manager);
    ASSERT_FALSE(mCameraOptionsManager->getTrailerSettingsManager(&manager).isOk());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
