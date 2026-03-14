/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayController.h"
#include "Animation.h"
#include "Consts.h"
#include "FrameAllocator.h"
#include "IConnectorInformationHandlerMock.h"
#include "ICrtcInfoProviderMock.h"
#include "IDrawManagerMock.h"
#include "IDrmDeviceMock.h"
#include "IFrameBufferHandlerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <numeric>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

enum {
    ERROR_VALUE = -1,
    SUCCESS_VALUE = 0,

    NUMBER_OF_BUFFERS = 2,
    NUMBER_OF_CONNECTORS = 2,
    FIRST_CONNECTOR_INDX = 0,
    SECOND_CONNECTOR_INDX = 1,
    FIRST_BUFFER_INDX = 0,
    SECOND_BUFFER_INDX = 1,

    FIRST_MODE_INDX = 0,

    DISPLAY_HEIGHT = 324, /*random value*/
    DISPLAY_WIDTH = 568,  /*random value*/
};

class DisplayControllerTest : public ::testing::Test {
public:
    DisplayControllerTest()
        : mDisplayController(mIDrmDeviceMock,
                             mIConnectorInformationHandlerMock,
                             mICrtcInfoProviderMock,
                             mIFrameBufferHandlerMock,
                             mIDrawManagerMock)
    {
        mConnectors.resize(NUMBER_OF_CONNECTORS);
        mConnectors[FIRST_CONNECTOR_INDX].connector_id = 123; /*random value*/
        mConnectors[FIRST_CONNECTOR_INDX].encoder_id = 324;   /*random value*/
        mConnectors[FIRST_CONNECTOR_INDX].connection = DRM_MODE_CONNECTED;
        mConnectors[FIRST_CONNECTOR_INDX].count_modes = 1; /*one mode created*/
        mConnectors[FIRST_CONNECTOR_INDX].modes = new drmModeModeInfo();
        mConnectors[FIRST_CONNECTOR_INDX].modes[FIRST_MODE_INDX].hdisplay = DISPLAY_WIDTH;
        mConnectors[FIRST_CONNECTOR_INDX].modes[FIRST_MODE_INDX].vdisplay = DISPLAY_HEIGHT;

        mConnectors[SECOND_CONNECTOR_INDX].connector_id = 234; /*random value*/
        mConnectors[SECOND_CONNECTOR_INDX].encoder_id = 534;   /*random value*/
        mConnectors[SECOND_CONNECTOR_INDX].connection = DRM_MODE_CONNECTED;
        mConnectors[SECOND_CONNECTOR_INDX].count_modes = 1; /*one mode created*/
        mConnectors[SECOND_CONNECTOR_INDX].modes = new drmModeModeInfo();
        mConnectors[SECOND_CONNECTOR_INDX].modes[FIRST_MODE_INDX].hdisplay = DISPLAY_WIDTH;
        mConnectors[SECOND_CONNECTOR_INDX].modes[FIRST_MODE_INDX].vdisplay = DISPLAY_HEIGHT;

        mResources.count_connectors = NUMBER_OF_CONNECTORS;
        mResources.connectors = new uint32_t[NUMBER_OF_CONNECTORS];
    }

    ~DisplayControllerTest() { Mock::VerifyAndClearExpectations(&mIDrmDeviceMock); }

protected:
    std::unique_ptr<IAnimation> prepareAnimation(uint32_t numberOfFrames)
    {
        auto animationHeader = std::make_unique<Header>();
        animationHeader->numOfFrames = numberOfFrames;
        animationHeader->imageSize = mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL;
        animationHeader->width = mScreenWidth;
        animationHeader->height = mScreenHeight;
        std::vector<std::unique_ptr<IFrame>> frames;
        FrameAllocator frameAllocator;
        for (uint32_t iFrame = 0; iFrame < animationHeader->numOfFrames; ++iFrame) {
            auto frame = frameAllocator.allocate(animationHeader->imageSize, 0);
            std::iota(frame->getData(), frame->getData() + animationHeader->imageSize, iFrame);
            frames.push_back(std::move(frame));
        }
        return std::make_unique<Animation>(std::move(animationHeader), std::move(frames));
    }

    NiceMock<IDrmDeviceMock> mIDrmDeviceMock;
    NiceMock<IConnectorInformationHandlerMock> mIConnectorInformationHandlerMock;
    NiceMock<ICrtcInfoProviderMock> mICrtcInfoProviderMock;
    NiceMock<IFrameBufferHandlerMock> mIFrameBufferHandlerMock;
    NiceMock<IDrawManagerMock> mIDrawManagerMock;
    DisplayController mDisplayController;
    drmModeRes mResources;
    std::vector<drmModeConnector> mConnectors;
    const int mScreenWidth = 2344;
    const int mScreenHeight = 4328;
};

TEST_F(DisplayControllerTest, trigger_all_destructors)
{
    auto displayController{std::make_unique<DisplayController>(
        mIDrmDeviceMock, mIConnectorInformationHandlerMock, mICrtcInfoProviderMock,
        mIFrameBufferHandlerMock, mIDrawManagerMock)};
}

TEST_F(DisplayControllerTest, successful_display_init_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrawManagerMock, setScreenSize(DISPLAY_WIDTH, DISPLAY_HEIGHT))
        .Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mICrtcInfoProviderMock, getCrtc(_, _)).Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetCreateFB(_)).WillRepeatedly(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIConnectorInformationHandlerMock, freeConnectors(connectorsInfo));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeResources(&mResources));
    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _)).Times(NUMBER_OF_CONNECTORS);
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, SUCCESS_VALUE);
}

TEST_F(DisplayControllerTest, init_failed_open_fd_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(ERROR_VALUE));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(DisplayControllerTest, init_failed_get_drm_resources_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(nullptr));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(DisplayControllerTest, init_failed_get_connectors_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> empty_connectors;
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(empty_connectors));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(DisplayControllerTest, init_failed_create_framebuffer1_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mICrtcInfoProviderMock, getConnectorRelatedCrtc(_)).Times(2);
    EXPECT_CALL(mIDrawManagerMock, setScreenSize(DISPLAY_WIDTH, DISPLAY_HEIGHT))
        .Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mICrtcInfoProviderMock, getCrtc(_, _)).Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetCreateFB(_)).WillRepeatedly(Return(ERROR_VALUE));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(DisplayControllerTest, init_failed_create_framebuffer2_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrawManagerMock, setScreenSize(DISPLAY_WIDTH, DISPLAY_HEIGHT))
        .Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mICrtcInfoProviderMock, getCrtc(_, _)).Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetCreateFB(_))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(ERROR_VALUE));
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetDestroyFB(_));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, SUCCESS_VALUE);
    testing::Mock::VerifyAndClearExpectations(&mIFrameBufferHandlerMock);
}

TEST_F(DisplayControllerTest, init_failed_no_such_file_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrawManagerMock, setScreenSize(DISPLAY_WIDTH, DISPLAY_HEIGHT))
        .Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mICrtcInfoProviderMock, getCrtc(_, _)).Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetCreateFB(_)).WillRepeatedly(Return(-ENOENT));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(DisplayControllerTest, failed_to_set_crtc_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrawManagerMock, setScreenSize(DISPLAY_WIDTH, DISPLAY_HEIGHT))
        .Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mICrtcInfoProviderMock, getCrtc(_, _)).Times(NUMBER_OF_CONNECTORS);
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetCreateFB(_)).WillRepeatedly(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIConnectorInformationHandlerMock, freeConnectors(connectorsInfo));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeResources(&mResources));
    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _))
        .WillRepeatedly(Return(ERROR_VALUE));
    int returnValue = mDisplayController.init();
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(DisplayControllerTest, show_back_buffer_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _))
        .WillRepeatedly(Return(SUCCESS_VALUE));

    mDisplayController.init();
    mDisplayController.showBackBuffer();
}

TEST_F(DisplayControllerTest, show_back_buffer_fail_invalid_crtc_fb_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(-EINVAL));

    mDisplayController.init();
    mDisplayController.showBackBuffer();
}

TEST_F(DisplayControllerTest, show_back_buffer_fail_flip_buffer_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(SUCCESS_VALUE))
        .WillOnce(Return(ERROR_VALUE));

    mDisplayController.init();
    mDisplayController.showBackBuffer();
}

TEST_F(DisplayControllerTest, show_back_buffer_do_nothing_if_resources_released)
{
    mDisplayController.freeDrmResources();
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).Times(0);
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).Times(0);
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources)).Times(0);
    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _)).Times(0);

    mDisplayController.showBackBuffer();
}

TEST_F(DisplayControllerTest, success_prepare_frame_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    mDisplayController.init();

    constexpr auto NUMBER_OF_FRAMES = 3; /*randomly*/
    const auto& testAnimation = prepareAnimation(NUMBER_OF_FRAMES);
    constexpr auto FIRST_FRAME_INDX = 0;
    EXPECT_CALL(mIDrawManagerMock, fillBufferWithFrame(_, _, _));
    mDisplayController.prepareFrame(*testAnimation, FIRST_FRAME_INDX);
}

TEST_F(DisplayControllerTest, fail_prepare_frame_test)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    mDisplayController.init();

    constexpr auto NUMBER_OF_FRAMES = 1; /*randomly*/
    const auto& testAnimation = prepareAnimation(NUMBER_OF_FRAMES);
    constexpr auto FRAME_INDX_OUT_BOUNDARIES = NUMBER_OF_FRAMES + 1;
    EXPECT_CALL(mIDrawManagerMock, fillBufferWithFrame(_, _, _)).Times(0);
    mDisplayController.prepareFrame(*testAnimation, FRAME_INDX_OUT_BOUNDARIES);
}

TEST_F(DisplayControllerTest, prepare_frame_do_nothing_if_resources_released)
{
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    mDisplayController.init();
    mDisplayController.freeDrmResources();

    constexpr auto NUMBER_OF_FRAMES = 3; /*randomly*/
    const auto& testAnimation = prepareAnimation(NUMBER_OF_FRAMES);
    constexpr auto FIRST_FRAME_INDX = 0;
    EXPECT_CALL(mIDrawManagerMock, fillBufferWithFrame(_, _, _)).Times(0);
    mDisplayController.prepareFrame(*testAnimation, FIRST_FRAME_INDX);
}

TEST_F(DisplayControllerTest, free_drm_resources_test)
{
    drmModeCrtc savedCrtc1;
    drmModeCrtc savedCrtc2;
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));

    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));

    EXPECT_CALL(mICrtcInfoProviderMock, getConnectorRelatedCrtc(_))
        .WillOnce(Return(&savedCrtc1))
        .WillOnce(Return(&savedCrtc2));
    mDisplayController.init();

    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _))
        .WillRepeatedly(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetDestroyFB(_))
        .Times(NUMBER_OF_BUFFERS * NUMBER_OF_CONNECTORS);
    mDisplayController.freeDrmResources();
}

TEST_F(DisplayControllerTest, free_drm_resources_fail_test)
{
    drmModeCrtc savedCrtc;
    EXPECT_CALL(mIDrmDeviceMock, open(_, _, _)).WillOnce(Return(SUCCESS_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mResources));
    std::vector<drmModeConnector*> connectorsInfo{&mConnectors[FIRST_CONNECTOR_INDX],
                                                  &mConnectors[SECOND_CONNECTOR_INDX]};
    EXPECT_CALL(mIConnectorInformationHandlerMock, getConnectedConnectors(&mResources))
        .WillOnce(Return(connectorsInfo));
    EXPECT_CALL(mICrtcInfoProviderMock, getConnectorRelatedCrtc(_))
        .WillOnce(Return(&savedCrtc))
        .WillOnce(Return(nullptr));
    mDisplayController.init();

    EXPECT_CALL(mIDrmDeviceMock, drmModeSetCrtc(_, _, _, _, _, _, _))
        .WillRepeatedly(Return(ERROR_VALUE));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeCrtc(_)).Times(1);
    EXPECT_CALL(mIFrameBufferHandlerMock, modesetDestroyFB(_))
        .Times(NUMBER_OF_BUFFERS * NUMBER_OF_CONNECTORS);
    mDisplayController.freeDrmResources();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
