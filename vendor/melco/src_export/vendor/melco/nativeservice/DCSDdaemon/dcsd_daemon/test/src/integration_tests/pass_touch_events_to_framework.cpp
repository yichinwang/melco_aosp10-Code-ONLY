/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "dcsd_event_reader.h"
#include "event_adapter.h"
#include "gpio_interrupt_handler.h"
#include "i2c_handler.h"
#include "inputdevice.h"
#include "protocol_handler.h"

#include "helpers/substitutor/common.h"
#include "sysapi/isysstub.h"
#include "sysapi/system_methods_wrapper.h"

#include "helpers/environment/environment.h"
#include "helpers/int_type_builder.h"
#include "helpers/knob_control_builder.h"
#include "helpers/substitutor/irq_gpio_imitator.h"
#include "helpers/substitutor/system_call_substitutor.h"
#include "helpers/touch_builder.h"
#include "helpers/version_builder.h"

constexpr int TOUCH_PRESENT_SZ = 4;
constexpr int TOUCH_ABSENT_SZ = 2;
constexpr int FIVE_TOUCH_MAX = 5;
constexpr int TWO_TOUCH_MAX = 2;

constexpr int VERSION_28 = 1;
constexpr int VERSION_29 = 0;

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

template <typename Ver, typename Generator>
class TouchGenerator {
public:
    using Point = typename Ver::Point;
    TouchGenerator(std::initializer_list<Point> points)
        : points_{points}
    {
    }
    virtual ~TouchGenerator() = default;
    TouchGenerator(TouchGenerator& other)
        : points_(other.points_)
    {
    }

    std::vector<uint8_t> makeTestData(size_t count, bool invalidateCRC = false)
    {
        assert(count <= points_.size());
        generator_.setMessageCounter(std::rand() & 0xFF);
        for (size_t i{}; i < count; ++i) {
            generator_.addPoint(points_[i]);
        }

        if (invalidateCRC) {
            size_t sz{generator_.getRawPacket().size()};
            std::vector<uint8_t> corrupted(generator_.getRawPacket());
            corrupted[sz - 2] = 0xAA;
            corrupted[sz - 1] = 0xAA;
            return corrupted;
        }
        else {
            return generator_.getRawPacket();
        }
    }

private:
    std::vector<Point> points_;
    Generator generator_;
};

template <typename Ver>
class TouchVerifier {
public:
    using Point = typename Ver::Point;
    TouchVerifier(std::shared_ptr<SystemCallsSubstitutor> sys, std::initializer_list<Point> points)
        : system_(sys)
        , points_(points)
    {
    }
    void checkResult(size_t count)
    {
        std::vector<Point> tst_points(count);

        for (size_t i{}; i < count; ++i) {
            tst_points[i] = points_[i];
        }

        auto touch_dev = std::dynamic_pointer_cast<TouchDeviceImitator>(
            system_->getImplementationByName(TOUCH_DEVICE_NAME));

        std::vector<input_event> ev(touch_dev->getEvents());
        ASSERT_EQ(ev.size(), calculateRecordsNumber(tst_points));
        auto inputEvents = ev.begin();
        int indx = 0;

        for (size_t i{}; i < tst_points.size(); i++, indx++) {
            ASSERT_EQ((*inputEvents).type, EV_ABS);
            ASSERT_EQ((*inputEvents).code, ABS_MT_SLOT);
            int slot = (*inputEvents++).value;
            ASSERT_EQ(slot, indx);

            ASSERT_EQ((*inputEvents).type, EV_ABS);
            ASSERT_EQ((*inputEvents).code, ABS_MT_TRACKING_ID);
            int track = (*inputEvents++).value;
            ASSERT_EQ(track, indx);

            ASSERT_EQ((*inputEvents).type, EV_ABS);
            ASSERT_EQ((*inputEvents).code, ABS_MT_POSITION_X);
            int x = (*inputEvents++).value;
            ASSERT_EQ(x, tst_points[i].x);

            ASSERT_EQ((*inputEvents).type, EV_ABS);
            ASSERT_EQ((*inputEvents).code, ABS_MT_POSITION_Y);
            int y = (*inputEvents++).value;
            ASSERT_EQ(y, tst_points[i].y);
        }

        for (size_t i{}; i < points_.size() - tst_points.size(); i++, indx++) {
            ASSERT_EQ((*inputEvents).type, EV_ABS);
            ASSERT_EQ((*inputEvents).code, ABS_MT_SLOT);
            int slot = (*inputEvents++).value;
            ASSERT_EQ(slot, indx);

            ASSERT_EQ((*inputEvents).type, EV_ABS);
            ASSERT_EQ((*inputEvents).code, ABS_MT_TRACKING_ID);
            int track = (*inputEvents++).value;
            ASSERT_EQ(track, -1);
        }
        ASSERT_EQ((*inputEvents).type, EV_SYN);
        ASSERT_EQ((*inputEvents).code, SYN_REPORT);
        int rep = (*inputEvents++).value;
        ASSERT_EQ(rep, 0);
    }

private:
    std::shared_ptr<SystemCallsSubstitutor> system_;
    std::vector<Point> points_;

    size_t calculateRecordsNumber(const std::vector<Point>& points)
    {
        size_t rz = 1;
        size_t points_left = points_.size();

        for (const Point& i : points) {
            if (i.touchPresent) {
                rz += TOUCH_PRESENT_SZ;
            }
            else {
                rz += TOUCH_ABSENT_SZ;
            }
            --points_left;
        }
        rz += TOUCH_ABSENT_SZ * points_left;
        return rz;
    }
};

class IntegrationTestV285Mt11Bit {
    constexpr static std::initializer_list<V28::Point> points = {{1, 2, 0, 0},
                                                                 {3, 4, 0, 0},
                                                                 {5, 6, 0, 0},
                                                                 {7, 8, 0, 0},
                                                                 {9, 9, 0, 0}};

public:
    IntegrationTestV285Mt11Bit(std::shared_ptr<SystemCallsSubstitutor> sys)
        : gen_(points)
        , verify_(sys, points)
    {
    }

    using Gen = TouchGenerator<V28, RawTouch5Mt11BitV28>;

    Gen gen_;
    TouchVerifier<V28> verify_;
};

class IntegrationTestV295Mt11Bit {
    constexpr static std::initializer_list<V29::Point> points = {{1, 2},
                                                                 {3, 4},
                                                                 {5, 6},
                                                                 {7, 8},
                                                                 {9, 9}};

public:
    IntegrationTestV295Mt11Bit(std::shared_ptr<SystemCallsSubstitutor> sys)
        : gen_(points)
        , verify_(sys, points)
    {
    }
    using Gen = TouchGenerator<V29, RawTouch5Mt11BitV29>;

    Gen gen_;
    TouchVerifier<V29> verify_;
};

class IntegrationTestV282Mt10Bit {
    constexpr static std::initializer_list<V28::Point> points = {{7, 8, 0, 0}, {9, 9, 0, 0}};

public:
    IntegrationTestV282Mt10Bit(std::shared_ptr<SystemCallsSubstitutor> sys)
        : gen_(points)
        , verify_(sys, points)
    {
    }
    using Gen = TouchGenerator<V28, RawTouch2Mt10Bit>;

    Gen gen_;
    TouchVerifier<V28> verify_;
};

class IntegrationTestV282Mt11Bit {
    constexpr static std::initializer_list<V28::Point> points = {{7, 8, 0, 0}, {9, 9, 0, 0}};

public:
    IntegrationTestV282Mt11Bit(std::shared_ptr<SystemCallsSubstitutor> sys)
        : gen_(points)
        , verify_(sys, points)
    {
    }
    using Gen = TouchGenerator<V28, RawTouch2Mt11Bit>;

    std::shared_ptr<SystemCallsSubstitutor> sys_;
    Gen gen_;

    TouchVerifier<V28> verify_;
};

constexpr std::initializer_list<V28::Point> IntegrationTestV285Mt11Bit::points;
constexpr std::initializer_list<V29::Point> IntegrationTestV295Mt11Bit::points;
constexpr std::initializer_list<V28::Point> IntegrationTestV282Mt10Bit::points;
constexpr std::initializer_list<V28::Point> IntegrationTestV282Mt11Bit::points;

class I_MRL15405_PassTouchEventsToFramework : public ::testing::Test {
public:
    I_MRL15405_PassTouchEventsToFramework()
        : env_()
    {
    }
    DcsdDaemonEnvironment env_;

    template <typename T>
    void setupEnvironment(uint8_t version,
                          uint8_t maxTouches,
                          DcsdType type,
                          uint8_t points,
                          bool brakeCRC = false)
    {
        env_.setupi2cVersion(RawVersion(version, 2, 3, maxTouches, type));
        std::this_thread::sleep_for(std::chrono::milliseconds(5));
        env_.preInitializationDone();
        env_.waitTillSetupDone();
        env_.addExtraListener(
            std::static_pointer_cast<IDcsdEventListener>(std::make_shared<InputTouchDevice>(
                env_.getVersion(), env_.getDescriptor(), env_.getSlavePath())));
        env_.listenersSetupFinished();

        T test(env_.system_);
        env_.addSubstitutedDataToI2C(test.gen_.makeTestData(points, brakeCRC));
    }

    template <typename T>
    void checkResult(uint8_t points)
    {
        T test(env_.system_);
        test.verify_.checkResult(points);
        env_.stopDaemonThread();
    }

    void runTest()
    {
        env_.imitInterrupt();
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }
    void TearDown() override
    {
        clearSysData();
        env_.imitLinkTerminate();
    }

private:
    void TestBody() override {}

    void clearSysData()
    {
        std::dynamic_pointer_cast<TouchDeviceImitator>(
            env_.system_->getImplementationByName(TOUCH_DEVICE_NAME))
            ->clearEvents();
    }
};

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_5Mt_11Bit_FiveTouchesArePresent)
{
    setupEnvironment<IntegrationTestV285Mt11Bit>(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 5);
    runTest();
    checkResult<IntegrationTestV285Mt11Bit>(5);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_5Mt_11Bit_ThreeTouchesArePresent)
{
    setupEnvironment<IntegrationTestV285Mt11Bit>(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 3);
    runTest();
    checkResult<IntegrationTestV285Mt11Bit>(3);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_5Mt_11Bit_NoTouches)
{
    setupEnvironment<IntegrationTestV285Mt11Bit>(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 0);
    runTest();
    checkResult<IntegrationTestV285Mt11Bit>(0);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_5Mt_11Bit_InvalidCRC)
{
    setupEnvironment<IntegrationTestV285Mt11Bit>(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 0, true);
    runTest();

    auto touch_dev = std::dynamic_pointer_cast<TouchDeviceImitator>(
        env_.system_->getImplementationByName(TOUCH_DEVICE_NAME));

    ASSERT_EQ(touch_dev->getEvents().size(), 0);
    env_.stopDaemonThread();
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V29_5Mt_11Bit_FiveTouchesArePresent)
{
    setupEnvironment<IntegrationTestV295Mt11Bit>(VERSION_29, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 5);
    runTest();
    checkResult<IntegrationTestV295Mt11Bit>(5);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V29_5Mt_11Bit_ThreeTouchesArePresent)
{
    setupEnvironment<IntegrationTestV295Mt11Bit>(VERSION_29, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 3);
    runTest();
    checkResult<IntegrationTestV295Mt11Bit>(3);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V29_5Mt_11Bit_NoTouches)
{
    setupEnvironment<IntegrationTestV295Mt11Bit>(VERSION_29, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 0);
    runTest();
    checkResult<IntegrationTestV295Mt11Bit>(0);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V29_5Mt_11Bit_InvalidCRC)
{
    setupEnvironment<IntegrationTestV295Mt11Bit>(VERSION_29, FIVE_TOUCH_MAX, DCSD_8_4L_MT, 0, true);
    runTest();

    auto touch_dev = std::dynamic_pointer_cast<TouchDeviceImitator>(
        env_.system_->getImplementationByName(TOUCH_DEVICE_NAME));

    ASSERT_EQ(touch_dev->getEvents().size(), 0);
    env_.stopDaemonThread();
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_10Bit_TwoTouchesArePresent)
{
    setupEnvironment<IntegrationTestV282Mt10Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_8_4P_MT, 2);
    runTest();
    checkResult<IntegrationTestV282Mt10Bit>(2);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_10Bit_OneTouchIsPresent)
{
    setupEnvironment<IntegrationTestV282Mt10Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_8_4P_MT, 1);
    runTest();
    checkResult<IntegrationTestV282Mt10Bit>(1);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_10Bit_NoTouches)
{
    setupEnvironment<IntegrationTestV282Mt10Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_8_4P_MT, 0);
    runTest();
    checkResult<IntegrationTestV282Mt10Bit>(0);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_10Bit_InvalidCRC)
{
    setupEnvironment<IntegrationTestV282Mt10Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_8_4P_MT, 0, true);
    runTest();

    auto touch_dev = std::dynamic_pointer_cast<TouchDeviceImitator>(
        env_.system_->getImplementationByName(TOUCH_DEVICE_NAME));

    ASSERT_EQ(touch_dev->getEvents().size(), 0);
    env_.stopDaemonThread();
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_11Bit_TwoTouchesArePresent)
{
    setupEnvironment<IntegrationTestV282Mt11Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_12_0P_MT, 2);
    runTest();
    checkResult<IntegrationTestV282Mt11Bit>(2);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_11Bit_OneTouchIsPresent)
{
    setupEnvironment<IntegrationTestV282Mt11Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_12_0P_MT, 1);
    runTest();
    checkResult<IntegrationTestV282Mt11Bit>(1);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_11Bit_NoTouches)
{
    setupEnvironment<IntegrationTestV282Mt11Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_12_0P_MT, 1);
    runTest();
    checkResult<IntegrationTestV282Mt11Bit>(1);
}

TEST_F(I_MRL15405_PassTouchEventsToFramework, DISABLED_V28_2Mt_11Bit_InvalidCRC)
{
    setupEnvironment<IntegrationTestV282Mt11Bit>(VERSION_28, TWO_TOUCH_MAX, DCSD_12_0P_MT, 1, true);
    runTest();

    auto touch_dev = std::dynamic_pointer_cast<TouchDeviceImitator>(
        env_.system_->getImplementationByName(TOUCH_DEVICE_NAME));

    ASSERT_EQ(touch_dev->getEvents().size(), 0);
    env_.stopDaemonThread();
}
