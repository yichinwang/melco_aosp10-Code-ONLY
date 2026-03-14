#include "gmock/gmock.h"
#include <EGLWindowManager.h>
#include <gtest/gtest.h>

extern bool mockEglDisplayNoDisplay;
extern bool mockEglInitialize;
extern bool mockEglCreateWindowNoSurface;
extern bool mockEglCreateContextNoContext;
extern int mockEglMakeCurrentReturn;

extern int mockTimesEglSwapBuffersCalled;
extern int mockTimesEglTerminateCalled;
extern int mockTimesEglDestroyContextCalled;
extern int mockTimesEglMakeCurrentCalled;
extern int mockTimesEglDestroySurfaceCalled;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::testing::Return;

class MockEGLWindowManager : public EGLWindowManager {
public:
    MockEGLWindowManager()
        : EGLWindowManager()
    {
    }

    MOCK_METHOD0(mockInitializePlatform, bool());
    MOCK_METHOD0(mockDestroyNativeDisplay, void());
    MOCK_METHOD0(mockDestroyNativeWindow, void());
    MOCK_METHOD0(mockCreateNativeDisplay, NativeDisplayType());
    MOCK_METHOD0(mockCreateNativeWindow, NativeWindowType());

    bool initializePlatform() override { return mockInitializePlatform(); }

    NativeDisplayType createNativeDisplay() override { return nullptr; }

    NativeWindowType createNativeWindow() override { return nullptr; }

    void destroyNativeDisplay() override { mockDestroyNativeDisplay(); }

    void destroyNativeWindow() override { mockDestroyNativeWindow(); }
};

TEST(libStartupHMI, testInit)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_TRUE(eglWindowManager.initialize());
}

TEST(libStartupHMI, testInitEGLNoDisplay)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = true;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_FALSE(eglWindowManager.initialize());
}

TEST(libStartupHMI, testInitEGLInitFalse)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = false;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_FALSE(eglWindowManager.initialize());
}

TEST(libStartupHMI, testInitEGLNoSurface)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = true;
    mockEglInitialize = true;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_FALSE(eglWindowManager.initialize());
}

TEST(libStartupHMI, testInitPlatformFalse)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(false));
    ASSERT_FALSE(eglWindowManager.initialize());
}

TEST(libStartupHMI, testClear)
{
    glMock::resetMocks();
    glMock::resetCounters();
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    eglWindowManager.clear();
    ASSERT_EQ(1, glMock::getGlClearTimesCalled());
}

TEST(libStartupHMI, testFlush)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    mockTimesEglSwapBuffersCalled = 0;
    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    eglWindowManager.flush();
    ASSERT_EQ(1, mockTimesEglSwapBuffersCalled);
}

TEST(libStartupHMI, testFinalize)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    mockTimesEglTerminateCalled = 0;
    mockTimesEglDestroyContextCalled = 0;
    mockTimesEglMakeCurrentCalled = 0;
    mockTimesEglDestroySurfaceCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));

    eglWindowManager.initialize();

    EXPECT_CALL(eglWindowManager, mockDestroyNativeWindow()).Times(1);
    EXPECT_CALL(eglWindowManager, mockDestroyNativeDisplay()).Times(1);

    eglWindowManager.finalize();

    ASSERT_EQ(0, mockTimesEglDestroyContextCalled);
    ASSERT_EQ(1, mockTimesEglMakeCurrentCalled);
    ASSERT_EQ(1, mockTimesEglDestroySurfaceCalled);
    ASSERT_EQ(1, mockTimesEglTerminateCalled);
}

TEST(libStartupHMI, testFinalizeNullDisplay)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = true;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    mockTimesEglTerminateCalled = 0;
    mockTimesEglDestroyContextCalled = 0;
    mockTimesEglMakeCurrentCalled = 0;
    mockTimesEglDestroySurfaceCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();

    EXPECT_CALL(eglWindowManager, mockDestroyNativeWindow()).Times(1);
    EXPECT_CALL(eglWindowManager, mockDestroyNativeDisplay()).Times(1);

    eglWindowManager.finalize();

    ASSERT_EQ(0, mockTimesEglDestroyContextCalled);
    ASSERT_EQ(0, mockTimesEglMakeCurrentCalled);
    ASSERT_EQ(0, mockTimesEglDestroySurfaceCalled);
    ASSERT_EQ(0, mockTimesEglTerminateCalled);
}

TEST(libStartupHMI, testFinalizeNullSurface)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = true;
    mockEglInitialize = true;

    mockTimesEglTerminateCalled = 0;
    mockTimesEglDestroyContextCalled = 0;
    mockTimesEglMakeCurrentCalled = 0;
    mockTimesEglDestroySurfaceCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();

    EXPECT_CALL(eglWindowManager, mockDestroyNativeWindow()).Times(1);
    EXPECT_CALL(eglWindowManager, mockDestroyNativeDisplay()).Times(1);

    eglWindowManager.finalize();

    ASSERT_EQ(0, mockTimesEglDestroyContextCalled);
    ASSERT_EQ(0, mockTimesEglMakeCurrentCalled);
    ASSERT_EQ(0, mockTimesEglDestroySurfaceCalled);
    ASSERT_EQ(1, mockTimesEglTerminateCalled);
}

TEST(libStartupHMI, testFinalizeNotEmptyEGLContexts)
{
    MockEGLWindowManager eglWindowManager;

    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    mockEglCreateContextNoContext = false;

    mockEglMakeCurrentReturn = 1;
    mockTimesEglTerminateCalled = 0;
    mockTimesEglDestroyContextCalled = 0;
    mockTimesEglMakeCurrentCalled = 0;
    mockTimesEglDestroySurfaceCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    eglWindowManager.switchCurrent();

    eglWindowManager.switchCurrent();

    EXPECT_CALL(eglWindowManager, mockDestroyNativeWindow()).Times(1);
    EXPECT_CALL(eglWindowManager, mockDestroyNativeDisplay()).Times(1);

    eglWindowManager.finalize();

    ASSERT_EQ(1, mockTimesEglDestroyContextCalled);
    ASSERT_EQ(3, mockTimesEglMakeCurrentCalled);
    ASSERT_EQ(1, mockTimesEglDestroySurfaceCalled);
    ASSERT_EQ(1, mockTimesEglTerminateCalled);
}

TEST(libStartupHMI, testSwitchCurrent)
{
    MockEGLWindowManager eglWindowManager;

    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    mockEglCreateContextNoContext = false;

    mockEglMakeCurrentReturn = 1;
    mockTimesEglMakeCurrentCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    ASSERT_TRUE(eglWindowManager.switchCurrent());

    ASSERT_EQ(1, mockTimesEglMakeCurrentCalled);
}

TEST(libStartupHMI, testSwitchCurrentCalledTwice)
{
    MockEGLWindowManager eglWindowManager;

    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    mockEglCreateContextNoContext = false;

    mockEglMakeCurrentReturn = 1;
    mockTimesEglMakeCurrentCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    ASSERT_TRUE(eglWindowManager.switchCurrent());
    ASSERT_TRUE(eglWindowManager.switchCurrent());

    ASSERT_EQ(2, mockTimesEglMakeCurrentCalled);
}

TEST(libStartupHMI, testSwitchCurrentNoContext)
{
    MockEGLWindowManager eglWindowManager;

    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    mockEglCreateContextNoContext = true;

    mockEglMakeCurrentReturn = 1;
    mockTimesEglMakeCurrentCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    ASSERT_FALSE(eglWindowManager.switchCurrent());
    ASSERT_EQ(0, mockTimesEglMakeCurrentCalled);
}

TEST(libStartupHMI, testSwitchCurrentMakeCurrentFalse)
{
    MockEGLWindowManager eglWindowManager;

    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    mockEglCreateContextNoContext = false;

    mockEglMakeCurrentReturn = 0;
    mockTimesEglMakeCurrentCalled = 0;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    eglWindowManager.initialize();
    ASSERT_FALSE(eglWindowManager.switchCurrent());
    ASSERT_EQ(1, mockTimesEglMakeCurrentCalled);
}

TEST(libStartupHMI, testGetEGLDisplay)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_TRUE(eglWindowManager.initialize());

    ASSERT_EQ((void*)1, eglWindowManager.getEGLDisplay());
}

TEST(libStartupHMI, testGetEGLSurface)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_TRUE(eglWindowManager.initialize());

    ASSERT_EQ((void*)1, eglWindowManager.getEGLSurface());
}

TEST(libStartupHMI, testGetNativeDisplay)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_TRUE(eglWindowManager.initialize());

    ASSERT_EQ(nullptr, eglWindowManager.getNativeDisplay());
}

TEST(libStartupHMI, testGetNativeWindow)
{
    MockEGLWindowManager eglWindowManager;
    mockEglDisplayNoDisplay = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    EXPECT_CALL(eglWindowManager, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_TRUE(eglWindowManager.initialize());

    ASSERT_EQ(nullptr, eglWindowManager.getNativeWindow());
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
