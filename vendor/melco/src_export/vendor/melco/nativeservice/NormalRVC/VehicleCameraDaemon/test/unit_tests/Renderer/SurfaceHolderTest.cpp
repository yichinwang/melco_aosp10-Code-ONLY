/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Renderer/SurfaceHolder.h"

#include <gui/SurfaceComposerClient.h>
#include <utils/String8.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::NiceMock;
using testing::Return;

const std::string NAME{"SomeName"};

class SurfaceHolderTest : public testing::Test {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mSession);
        ASSERT_TRUE(mMockSession);
    }

    sp<SurfaceComposerClient> mSession{new SurfaceComposerClient()};
    std::shared_ptr<MockSurfaceComposerClient> mMockSession{getMockSurfaceComposerClientPtr()};
    sp<SurfaceControl> mSurfaceControl{nullptr};
    NiceMock<MockSurfaceControl>* mMockSurfaceControl{nullptr};
    sp<Surface> mSurface{nullptr};

    void createSurfaceControl()
    {
        mMockSurfaceControl = new NiceMock<MockSurfaceControl>();
        mSurfaceControl = mMockSurfaceControl;
        mSurface = new Surface();
        EXPECT_CALL(*mMockSession, createSurface(String8("VEHICLE" + NAME + "CAMERA"), WIDTH,
                                                 HEIGHT, PIXEL_FORMAT))
            .WillOnce(Return(mSurfaceControl));
        EXPECT_CALL(*mMockSurfaceControl, getSurface()).WillRepeatedly(Return(mSurface));
    }

    static const int WIDTH = 640, HEIGHT = 480, PIXEL_FORMAT = 0, LAYER_NUMBER = 0;

    SurfaceHolder surfaceHolder{NAME, LAYER_NUMBER, PIXEL_FORMAT, mSession};
};

TEST_F(SurfaceHolderTest, createSurface_failsWithWrongResolution)
{
    ASSERT_FALSE(surfaceHolder.createSurface());
}

TEST_F(SurfaceHolderTest, createSurface_failsWithoutSurfaceControl)
{
    // mSurfaceControl is still nullptr
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    EXPECT_CALL(*mMockSession,
                createSurface(String8("VEHICLE" + NAME + "CAMERA"), WIDTH, HEIGHT, PIXEL_FORMAT))
        .WillOnce(Return(mSurfaceControl));

    ASSERT_FALSE(surfaceHolder.createSurface());
}

TEST_F(SurfaceHolderTest, createSurface_falisWithoutSurface)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    mMockSurfaceControl = new NiceMock<MockSurfaceControl>();
    mSurfaceControl = mMockSurfaceControl;
    EXPECT_CALL(*mMockSession,
                createSurface(String8("VEHICLE" + NAME + "CAMERA"), WIDTH, HEIGHT, PIXEL_FORMAT))
        .WillOnce(Return(mSurfaceControl));
    EXPECT_CALL(*mMockSurfaceControl, getSurface());

    ASSERT_FALSE(surfaceHolder.createSurface());
}

TEST_F(SurfaceHolderTest, createSurface_succeeds)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    createSurfaceControl();

    ASSERT_TRUE(surfaceHolder.createSurface());

    // succeeds at the repeated call
    ASSERT_TRUE(surfaceHolder.createSurface());
}

TEST_F(SurfaceHolderTest, showSurface_failsBeforeSurfaceHolderCreation)
{
    ASSERT_FALSE(surfaceHolder.showSurface());
}

TEST_F(SurfaceHolderTest, showSurface_succeeds)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    createSurfaceControl();
    ASSERT_TRUE(surfaceHolder.createSurface());
    ASSERT_FALSE(surfaceHolder.isSurfaceVisible());

    EXPECT_CALL(*mMockSurfaceControl, show()).WillOnce(Return(android::OK));

    ASSERT_TRUE(surfaceHolder.showSurface());
    ASSERT_TRUE(surfaceHolder.isSurfaceVisible());
    ASSERT_EQ("VEHICLE" + NAME + "CAMERA", surfaceHolder.getSurfaceName());
}

TEST_F(SurfaceHolderTest, hideSurface_failsBeforeSurfaceHolderCreation)
{
    ASSERT_FALSE(surfaceHolder.hideSurface());
}

TEST_F(SurfaceHolderTest, hideSurface_succeeds)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    createSurfaceControl();
    ASSERT_TRUE(surfaceHolder.createSurface());

    EXPECT_CALL(*mMockSurfaceControl, hide()).WillOnce(Return(android::OK));
    ASSERT_TRUE(surfaceHolder.hideSurface());
}

TEST_F(SurfaceHolderTest, setPosition_setSize)
{
    const int X = 10, Y = 20;
    const int W = 100, H = 200;

    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    createSurfaceControl();

    ASSERT_EQ(surfaceHolder.setPosition(X, Y), android::BAD_VALUE);
    ASSERT_EQ(surfaceHolder.setSize(W, H), android::BAD_VALUE);

    ASSERT_TRUE(surfaceHolder.createSurface());

    ASSERT_NE(mSurfaceControl, nullptr);
    EXPECT_CALL(*mSurfaceControl, setPosition(X, Y)).WillOnce(Return(android::OK));
    EXPECT_CALL(*mSurfaceControl, setSize(W, H)).WillOnce(Return(android::OK));
    ASSERT_EQ(surfaceHolder.setPosition(X, Y), android::OK);
    ASSERT_EQ(surfaceHolder.setSize(W, H), android::OK);
}

TEST_F(SurfaceHolderTest, operatorBool_wrongSurfaceControl)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);

    // No surface control created yet
    ASSERT_FALSE(surfaceHolder);

    EXPECT_CALL(*mMockSession,
                createSurface(String8("VEHICLE" + NAME + "CAMERA"), WIDTH, HEIGHT, PIXEL_FORMAT))
        .WillOnce(Return(nullptr));
    ASSERT_FALSE(surfaceHolder.createSurface());

    // There is a surface control but the surface is invalid
    ASSERT_FALSE(surfaceHolder);
}
TEST_F(SurfaceHolderTest, operatorBool_wrongSurface)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);

    mMockSurfaceControl = new NiceMock<MockSurfaceControl>();
    mSurfaceControl = mMockSurfaceControl;
    EXPECT_CALL(*mMockSession,
                createSurface(String8("VEHICLE" + NAME + "CAMERA"), WIDTH, HEIGHT, PIXEL_FORMAT))
        .WillOnce(Return(mSurfaceControl));
    EXPECT_CALL(*mMockSurfaceControl, getSurface()).WillRepeatedly(Return(nullptr));
    ASSERT_FALSE(surfaceHolder.createSurface());

    // There is surface control but the surface is still not set
    ASSERT_FALSE(surfaceHolder);
}
TEST_F(SurfaceHolderTest, operatorBool_correctSurfaceHolder)
{
    surfaceHolder.setDisplayInfo(WIDTH, HEIGHT);
    createSurfaceControl();
    ASSERT_TRUE(surfaceHolder.createSurface());

    // Now the surface holder is valid
    ASSERT_TRUE(surfaceHolder);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
