/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Renderer/SurfaceHMICameraEventAdapter.h"
#include "Renderer/MockISurfaceHMICameraEventListener.h"

using ::testing::Mock;
using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class SurfaceHMICameraEventAdapterTest : public ::testing::Test {
protected:
    SurfaceHMICameraEventAdapterTest()
        : mCameraActivatedAdapter{}
    {
        mCameraActivatedAdapter.addListener(mSurfaceHMICameraEventListener);
    }
    MockISurfaceHMICameraEventListener mSurfaceHMICameraEventListener;
    SurfaceHMICameraEventAdapter mCameraActivatedAdapter;
};

TEST_F(SurfaceHMICameraEventAdapterTest, Started)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Unavailable)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUnavailable, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Unavailable_Started_OneCamera)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(1);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUnavailable, ECameraTarget::MainCam));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Started_Unavailable_OneCamera)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(1);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUnavailable, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Started_Twice_OneCamera)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(1);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, ActivatedEngMode)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(0);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedEngMode, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, ActivatedManually)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(0);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Activated)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(0);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Updated)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(0);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Deactivated_NotStarted)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(false)).Times(0);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Deactivated_AlreadyStarted)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(1);
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(false)).Times(1);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
}

TEST_F(SurfaceHMICameraEventAdapterTest, Activated_Deactivated_SeveralCameras)
{
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(true)).Times(3);
    EXPECT_CALL(mSurfaceHMICameraEventListener, onCameraActivated(false)).Times(1);

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam2));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::OptionCam2));

    mCameraActivatedAdapter.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
}
