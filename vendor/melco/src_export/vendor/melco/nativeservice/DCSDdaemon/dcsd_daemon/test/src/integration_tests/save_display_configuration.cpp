/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "external_controls_handler/devinfo_updater.h"
#include "helpers/environment/environment.h"
#include "helpers/substitutor/common.h"
#include "helpers/substitutor/me_devinfo_imitatator.h"

#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

constexpr int FIVE_TOUCH_MAX = 5;
constexpr int TWO_TOUCH_MAX = 2;
constexpr int NO_TOUCH_MAX = 0;

constexpr char INVALID_PARTITION_CRC_DATA[PARTITION_SIZE] = {"display dcsd 1024 768 90 BEDA"};
constexpr char RANDOM_DATA[PARTITION_SIZE] = {"akadj<>f\'\'_)(\"№%*_\"№(ыsjdf"};

struct DCSDVersion final {
    uint8_t major;
    uint8_t minor;
    uint8_t patch;
    uint8_t touchPoints;
    DcsdType dcsdType;
};

namespace {
constexpr int PARTITION_COUNT = 16;
}

class I_MRL18122_SaveDisplayConfiguration : public ::testing::Test {
    using DisplayResolution = std::pair<DcsdType, DisplayType>;
    using DisplayVersion = std::pair<DcsdType, DCSDVersion>;

public:
    I_MRL18122_SaveDisplayConfiguration() {}

    DCSDVersion getDCSDVersion(DcsdType type)
    {
        auto dr = std::find_if(versions.begin(), versions.end(),
                               [&type](DisplayVersion v) { return v.first == type; });

        if (dr != versions.end()) {
            return dr->second;
        }
        else {
            fprintf(stderr, "Error in makeExpectedPartitionValue() unknown DcsdType %d\n", type);
            return {};
        }
    }

    void setupEnvironment(DCSDVersion version,
                          std::string partitionInitValue = "",
                          DcsdType partition_type = DCSD_TYPE_MAXVAL)
    {
        env_.setupi2cVersion(RawVersion(version.major, version.minor, version.patch,
                                        version.touchPoints, version.dcsdType));
        std::this_thread::sleep_for(std::chrono::milliseconds(5));

        if (partitionInitValue.empty()) {
            if (partition_type == DCSD_TYPE_MAXVAL) {
                fillPartitionWithContent(makeExpectedPartitionValue(version.dcsdType), true);
            }
            else {
                fillPartitionWithContent(makeExpectedPartitionValue(partition_type), true);
            }
        }
        else {
            fillPartitionWithContent(partitionInitValue, false);
        }

        env_.preInitializationDone();
        env_.waitTillSetupDone();
        env_.listenersSetupFinished();
    }

    data_file_t getWriteResult()
    {
        auto devinfo = std::dynamic_pointer_cast<MeDevinfoImitatator>(
            env_.system_->getImplementationByName(ME_DEVINFO_DEVICE_NAME));
        return devinfo->getWriteBuffer();
    }

    uint32_t getReadCountAndReset()
    {
        auto devinfo = std::dynamic_pointer_cast<MeDevinfoImitatator>(
            env_.system_->getImplementationByName(ME_DEVINFO_DEVICE_NAME));
        auto ret = devinfo->getReadBufferCounter();
        devinfo->resetReadBufferCounter();
        return ret;
    }

    void runTest()
    {
        env_.imitLinkInt();
        env_.imitInterrupt();
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
    }

    std::string makeExpectedPartitionValue(DcsdType type)
    {
        std::array<char, 512> value;
        auto dr = std::find_if(displays.begin(), displays.end(),
                               [&type](DisplayResolution r) { return r.first == type; });

        if (dr != displays.end()) {
            DisplayType dt = dr->second;
            sprintf(value.data(), "display %s %d %d %d ", dt.getType().c_str(), dt.getWidth(),
                    dt.getHeight(), dt.getAngle());
        }
        else {
            fprintf(stderr, "Error in makeExpectedPartitionValue() unknown DcsdType %d\n", type);
        }
        return value.data();
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }
    void TearDown() override
    {
        env_.stopDaemonThread();
        env_.imitLinkTerminate();
    }

    void fillPartitionWithContent(std::string value,
                                  bool calculateCRC,
                                  int part_num = PARTITION_NUM)
    {
        if (calculateCRC) {
            Crc16 crc(0xFFFF);
            uint16_t crcVal = crc(reinterpret_cast<const uint8_t*>(value.data()), value.size());
            sprintf(contentWithCrc[part_num].data(), "%s%X ", value.data(), crcVal);
        }
        else {
            sprintf(contentWithCrc[part_num].data(), "%s", value.data());
        }

        auto devinfo = std::dynamic_pointer_cast<MeDevinfoImitatator>(
            env_.system_->getImplementationByName(ME_DEVINFO_DEVICE_NAME));
        devinfo->resetWriteBuffer();
        devinfo->setReadBuffer(contentWithCrc);
    }

    DcsdDaemonEnvironment env_;
    data_file_t contentWithCrc;

private:
    void TestBody() override {}

    std::array<DisplayResolution, 13> displays = {{
        {DCSD84_NOMT, {DisplayType::DCSD_TYPE, 0xFFFF, 0xFFFF, 0xFFFF}},
        {DCSD_8_4P_MT, {DisplayType::DCSD_TYPE, 0xFFFF, 0xFFFF, 0xFFFF}},
        {DCSD_8_4L_MT, {DisplayType::DCSD_TYPE, 1024, 768, 0}},
        {DCSD_10_1L_MT, {DisplayType::DCSD_TYPE, 1920, 1200, 0}},
        {DCSD_10_1L_MT_CC, {DisplayType::DCSD_TYPE, 1920, 1200, 0}},
        {DCSD_12_0P_MT, {DisplayType::DCSD_TYPE, 0xFFFF, 0xFFFF, 0xFFFF}},
        {DCSD_12_0L_MT_CC, {DisplayType::DCSD_TYPE, 1920, 1200, 0}},
        {DCSD_7_0L_MT_CL, {DisplayType::DCSD_TYPE, 0xFFFF, 0xFFFF, 0xFFFF}},
        {DCSD_7_0L_MT, {DisplayType::DCSD_TYPE, 1280, 768, 0}},
        {DCSD_10_25L_MT, {DisplayType::DCSD_TYPE, 1920, 720, 0}},
        {DCSD_12_3L_MT, {DisplayType::DCSD_TYPE, 0xFFFF, 0xFFFF, 0xFFFF}},
        {static_cast<DcsdType>(0x0C), {DisplayType::DCSD_TYPE, 1920, 1200, 270}},
        {static_cast<DcsdType>(0x0D), {DisplayType::DCSD_TYPE, 1920, 1200, 270}},
    }};

    std::array<DisplayVersion, 13> versions = {{
        {DCSD84_NOMT, {1, 2, 3, NO_TOUCH_MAX, DCSD84_NOMT}},
        {DCSD_8_4P_MT, {1, 2, 3, NO_TOUCH_MAX, DCSD_8_4P_MT}},
        {DCSD_8_4L_MT, {1, 2, 3, TWO_TOUCH_MAX, DCSD_8_4L_MT}},
        {DCSD_10_1L_MT, {1, 2, 3, FIVE_TOUCH_MAX, DCSD_10_1L_MT}},
        {DCSD_10_1L_MT_CC, {1, 2, 3, FIVE_TOUCH_MAX, DCSD_10_1L_MT_CC}},
        {DCSD_12_0P_MT, {1, 2, 3, TWO_TOUCH_MAX, DCSD_12_0P_MT}},
        {DCSD_12_0L_MT_CC, {1, 2, 3, FIVE_TOUCH_MAX, DCSD_12_0L_MT_CC}},
        {DCSD_7_0L_MT_CL, {1, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL}},
        {DCSD_7_0L_MT, {1, 2, 3, TWO_TOUCH_MAX, DCSD_7_0L_MT}},
        {DCSD_10_25L_MT, {1, 2, 3, TWO_TOUCH_MAX, DCSD_10_25L_MT}},
        {DCSD_12_3L_MT, {1, 2, 3, TWO_TOUCH_MAX, DCSD_12_3L_MT}},
        {static_cast<DcsdType>(0x0C), {1, 2, 3, FIVE_TOUCH_MAX, static_cast<DcsdType>(0x0C)}},
        {static_cast<DcsdType>(0x0D), {1, 2, 3, FIVE_TOUCH_MAX, static_cast<DcsdType>(0x0D)}},
    }};
};

TEST_F(I_MRL18122_SaveDisplayConfiguration, DISABLED_CheckAccessToFileSystem)
{
    for (int t = DCSD_TYPE_OFFSET; t < DCSD_TYPE_MAXVAL; ++t) {
        setupEnvironment(getDCSDVersion(static_cast<DcsdType>(t)));
        runTest();

        ASSERT_EQ(PARTITION_COUNT, getReadCountAndReset());
    }
}

TEST_F(I_MRL18122_SaveDisplayConfiguration, DISABLED_WriteDisplayConfiguration_EmptyCase)
{
    setupEnvironment(getDCSDVersion(DCSD84_NOMT), RANDOM_DATA);
    runTest();
    auto wr = getWriteResult();

    ASSERT_EQ(PARTITION_COUNT, wr.size());
    ASSERT_EQ(makeExpectedPartitionValue(DCSD84_NOMT).data(), wr.data()->data());
}

TEST_F(I_MRL18122_SaveDisplayConfiguration, DISABLED_WriteDisplayConfiguration_InvalidCase)
{
    setupEnvironment(getDCSDVersion(DCSD84_NOMT), INVALID_PARTITION_CRC_DATA);
    runTest();
    auto wr = getWriteResult();

    ASSERT_EQ(PARTITION_COUNT, wr.size());
    ASSERT_EQ(makeExpectedPartitionValue(DCSD84_NOMT).data(), wr.data()->data());
}

TEST_F(I_MRL18122_SaveDisplayConfiguration, DISABLED_WriteDisplayConfiguration_DisplayChanged)
{
    setupEnvironment(getDCSDVersion(DCSD84_NOMT), "", DCSD_12_0L_MT_CC);
    runTest();
    auto wr = getWriteResult();

    ASSERT_EQ(PARTITION_COUNT, wr.size());
    ASSERT_EQ(makeExpectedPartitionValue(DCSD_12_0L_MT_CC).data(), wr.data()->data());
}
