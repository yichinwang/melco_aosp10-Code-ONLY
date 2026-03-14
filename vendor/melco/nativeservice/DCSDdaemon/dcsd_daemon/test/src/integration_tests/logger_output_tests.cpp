#include <gtest/gtest.h>

#include <helpers/environment/environment.h>

#include <helpers/button_control_builder.h>
#include <helpers/int_type_builder.h>
#include <helpers/knob_control_builder.h>
#include <helpers/string_log_adapter.h>
#include <helpers/touch_builder.h>

#include <dcsd_logger.h>

constexpr int FIVE_TOUCH_MAX = 5;
constexpr int TWO_TOUCH_MAX = 2;
constexpr int ONE_TOUCH_MAX = 1;

constexpr int VERSION_28 = 1;
constexpr int VERSION_29 = 0;

constexpr int HEADER_PUT_COUNT = 5;
constexpr int CRC_PUT_COUNT = 1;
constexpr int V29_NUMBER_OF_FIELD = 3;
constexpr int V28_NUMBER_OF_FIELD = 5;
constexpr int BROWSE_ENTER_POSITION = 2;
constexpr int SCREEN_OFF_POSITION = 3;
constexpr int MUTE_POSITION = 4;
constexpr int VOLUME_VALUE_POSITION = 2;
constexpr int VOLUME_DIRECTION_POSITION = 3;
constexpr int TUNE_VALUE_POSITION = 4;
constexpr int TUNE_DIRECTION_POSITION = 5;
constexpr int DCSD5MT11BITV29_LOGDOG_ID = 0x79;
constexpr int DCSD_INFO_LOGDOG_ID = 0x80;

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

class I_MRL15862_LogdogTest : public ::testing::Test {
public:
    I_MRL15862_LogdogTest()
        : env_()
    {
    }

    void registerLogger()
    {
        logAdapter_ = std::make_shared<StringLogAdapter>();
        logdogRegisters_ = std::make_shared<StringLogAdapter>();
        logger_ =
            std::make_shared<DcsdLogger>(env_.getProtoDescriptor(), logAdapter_, logdogRegisters_);
    }

    void verifyV29T5(std::vector<V29::Point> in, std::vector<std::string> result)
    {
        size_t putCount = in.size() * V29_NUMBER_OF_FIELD + HEADER_PUT_COUNT + CRC_PUT_COUNT;
        verifyV29(in, result, putCount);
    }

    void verifyV28T5(std::vector<V28::Point> in, std::vector<std::string> result)
    {
        size_t putCount = in.size() * V28_NUMBER_OF_FIELD + HEADER_PUT_COUNT + CRC_PUT_COUNT;
        verifyV28(in, result, putCount);
    }

    void verifyV29T2(std::vector<V29::Point> in, std::vector<std::string> result)
    {
        size_t putCount = in.size() * V29_NUMBER_OF_FIELD + HEADER_PUT_COUNT + CRC_PUT_COUNT;
        verifyV29(in, result, putCount);
    }

    void verifyV28T2(std::vector<V28::Point> in, std::vector<std::string> result)
    {
        size_t putCount = in.size() * V28_NUMBER_OF_FIELD + HEADER_PUT_COUNT + CRC_PUT_COUNT;
        verifyV28(in, result, putCount);
    }

    void verifyV28(std::vector<V28::Point> in, std::vector<std::string> result, size_t putCount)
    {
        ASSERT_EQ(putCount, result.size());

        size_t resultIndex = HEADER_PUT_COUNT;
        for (size_t i = 0; i < in.size(); i++) {
            ASSERT_EQ(std::to_string(in[i].touchPresent), result[resultIndex++]);
            ASSERT_EQ(std::to_string(in[i].x), result[resultIndex++]);
            ASSERT_EQ(std::to_string(in[i].y), result[resultIndex++]);
            ASSERT_EQ(std::to_string(in[i].velocityX), result[resultIndex++]);
            ASSERT_EQ(std::to_string(in[i].velocityY), result[resultIndex++]);
        }
    }

    void verifyV29(std::vector<V29::Point> in, std::vector<std::string> result, size_t putCount)
    {
        ASSERT_EQ(putCount, result.size());

        size_t resultIndex = HEADER_PUT_COUNT;
        for (size_t i = 0; i < in.size(); i++) {
            ASSERT_EQ(std::to_string(in[i].touchPresent), result[resultIndex++]);
            ASSERT_EQ(std::to_string(in[i].x), result[resultIndex++]);
            ASSERT_EQ(std::to_string(in[i].y), result[resultIndex++]);
        }
    }

    void addSubstDataWithType(const std::vector<uint8_t>& type, const std::vector<uint8_t>& data)
    {
        env_.addSubstitutedDataToI2C(type);
        env_.addSubstitutedDataToI2C(data);
    }

    void startUpDaemon(bool payloadPresent)
    {
        env_.preInitializationDone();
        env_.waitTillSetupDone();
        registerLogger();
        env_.addExtraListener(logger_);
        env_.listenersSetupFinished();
        env_.imitLinkInt();

        bool writeSuccess = waitForWriteFlag();  // waiting for DCSD info write
        ASSERT_EQ(true, writeSuccess);

        if (payloadPresent) {
            env_.imitInterrupt();

            writeSuccess = waitForWriteFlag();  // waiting for payload write
            ASSERT_EQ(true, writeSuccess);
        }
        // note: to process additional message(s) in your test case you should add extra
        // block(s) with addSubstitutedDataToI2C , imitInterrupt and waitForWriteFlag
    }

    bool waitForWriteFlag()
    {
        bool ret = false;
        for (int i = 0; i < 20; i++) {
            if (logAdapter_->getWriteFlag()) {
                ret = true;
                logAdapter_->setWriteFlag(false);
                break;
            }
            else {
                std::this_thread::sleep_for(std::chrono::milliseconds(100));
            }
        }
        return ret;
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }
    void TearDown() override
    {
        env_.stopDaemonThread();
        env_.imitLinkTerminate();
    }

    DcsdDaemonEnvironment env_;
    std::shared_ptr<StringLogAdapter> logAdapter_;
    std::shared_ptr<StringLogAdapter> logdogRegisters_;
    std::shared_ptr<DcsdLogger> logger_;
};

TEST_F(I_MRL15862_LogdogTest, DISABLED_Dcsd_Info)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, ONE_TOUCH_MAX, DCSD84_NOMT));

    int putCount = 4;

    startUpDaemon(false);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD_INFO_LOGDOG_ID, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::stoi(data[0]), env_.getProtoDescriptor().getDcsdType());
    ASSERT_EQ(std::stoi(data[1]), env_.getProtoDescriptor().getProtocol());
    ASSERT_EQ(std::stoi(data[2]), env_.getProtoDescriptor().getMaxX());
    ASSERT_EQ(std::stoi(data[3]), env_.getProtoDescriptor().getMaxY());
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I1_P1_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, ONE_TOUCH_MAX, DCSD84_NOMT));

    uint16_t x = 17;
    uint16_t y = 23;
    RawTouchLite generator(x, y, true);
    int putCount = 9;

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_TOUCH_LITE, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::to_string(x), data[6]);
    ASSERT_EQ(std::to_string(y), data[7]);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V29_P5_correct_case_with_int_type)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));

    std::initializer_list<V29::Point> points = {
        {17, 23}, {32, 44}, {0, 2024}, {14, 2047}, {19, 93}};
    RawTouch5Mt11Bit<V29> generator(points);
    const RawIntType intType = RawIntType(IntType::INT_TYPE_TOUCH);

    addSubstDataWithType(intType.getRawPacket(), generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V29::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD5MT11BITV29_LOGDOG_ID, logAdapter_->getLogdogId());
    verifyV29T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V29_P5_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V29::Point> points = {
        {17, 23}, {32, 44}, {0, 2024}, {14, 2047}, {19, 93}};
    RawTouch5Mt11Bit<V29> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V29::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD5MT11BITV29_LOGDOG_ID, logAdapter_->getLogdogId());
    verifyV29T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V29_P4_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V29::Point> points = {
        {17, 23}, {32, 44}, {0, 6}, {20, 2047}, {0, 0, false}};
    RawTouch5Mt11Bit<V29> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V29::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD5MT11BITV29_LOGDOG_ID, logAdapter_->getLogdogId());
    verifyV29T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V29_P3_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V29::Point> points = {
        {17, 23}, {0, 6}, {20, 2047}, {0, 0, false}, {0, 0, false}};
    RawTouch5Mt11Bit<V29> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V29::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD5MT11BITV29_LOGDOG_ID, logAdapter_->getLogdogId());
    verifyV29T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V29_P2_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V29::Point> points = {
        {17, 23}, {20, 2047}, {0, 0, false}, {0, 0, false}, {0, 0, false}};
    RawTouch5Mt11Bit<V29> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V29::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD5MT11BITV29_LOGDOG_ID, logAdapter_->getLogdogId());
    verifyV29T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V29_P1_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V29::Point> points = {
        {20, 2047}, {0, 0, false}, {0, 0, false}, {0, 0, false}, {0, 0, false}};
    RawTouch5Mt11Bit<V29> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V29::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(DCSD5MT11BITV29_LOGDOG_ID, logAdapter_->getLogdogId());
    verifyV29T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V28_P5_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V28::Point> points = {
        {17, 23, 13, 46}, {32, 44, 9, 11}, {0, 2024, 17, 21}, {14, 2047, 7, 4}, {19, 93, 9, 12}};
    RawTouch5Mt11Bit<V28> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT5_11BIT, logAdapter_->getLogdogId());
    verifyV28T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V28_P4_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V28::Point> points = {
        {17, 23, 11, 12}, {32, 44, 23, 45}, {0, 6, 1, 12}, {20, 2047, 21, 23}, {0, 0, 0, 0, false}};
    RawTouch5Mt11Bit<V28> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT5_11BIT, logAdapter_->getLogdogId());
    verifyV28T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V28_P3_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V28::Point> points = {{17, 23, 13, 15},
                                                {0, 6, 17, 21},
                                                {20, 2047, 9, 5},
                                                {0, 0, 0, 0, false},
                                                {0, 0, 0, 0, false}};
    RawTouch5Mt11Bit<V28> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT5_11BIT, logAdapter_->getLogdogId());
    verifyV28T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V28_P2_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V28::Point> points = {{17, 23, 15, 17},
                                                {20, 2047, 19, 24},
                                                {0, 0, 0, 0, false},
                                                {0, 0, 0, 0, false},
                                                {0, 0, 0, 0, false}};
    RawTouch5Mt11Bit<V28> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT5_11BIT, logAdapter_->getLogdogId());
    verifyV28T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I5_11B_V28_P1_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));

    std::initializer_list<V28::Point> points = {{20, 2047, 17, 34},
                                                {0, 0, 0, 0, false},
                                                {0, 0, 0, 0, false},
                                                {0, 0, 0, 0, false},
                                                {0, 0, 0, 0, false}};
    RawTouch5Mt11Bit<V28> generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT5_11BIT, logAdapter_->getLogdogId());
    verifyV28T5(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I2_11B_V28_P1_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, TWO_TOUCH_MAX, DCSD_12_0P_MT));

    std::initializer_list<V28::Point> points = {{17, 2047, 13, 41}, {0, 0, 0, 0, false}};

    RawTouch2Mt11Bit generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT2_11BIT, logAdapter_->getLogdogId());
    verifyV28T2(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I2_10B_V28_P1_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, TWO_TOUCH_MAX, DCSD_8_4P_MT));

    std::initializer_list<V28::Point> points = {{17, 1023, 14, 45}, {0, 0, 0, 0, false}};
    RawTouch2Mt10Bit generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT2_10BIT, logAdapter_->getLogdogId());
    verifyV28T2(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I2_10B_V28_P2_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, TWO_TOUCH_MAX, DCSD_8_4P_MT));

    std::initializer_list<V28::Point> points = {{19, 1023, 11, 13}, {16, 21, 21, 53}};
    RawTouch2Mt10Bit generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT2_10BIT, logAdapter_->getLogdogId());
    verifyV28T2(vec, data);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_I2_11B_V28_P2_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, TWO_TOUCH_MAX, DCSD_12_0P_MT));

    std::initializer_list<V28::Point> points = {{19, 2047, 35, 41}, {16, 21, 18, 42}};
    RawTouch2Mt11Bit generator(points);

    env_.addSubstitutedDataToI2C(generator.getRawPacket());
    startUpDaemon(true);

    std::vector<V28::Point> vec{points};
    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_MT2_11BIT, logAdapter_->getLogdogId());
    verifyV28T2(vec, data);
}

// TEST_F(I_MRL15862_LogdogTest, I2_P5_incorrect_case)
//{
//    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, TWO_TOUCH_MAX, DCSD_12_0P_MT));
//    int emptySize = 0;

//    std::initializer_list<V29::Point> points = {{17, 23}, {32, 44}, {0, 6}, {74, 83}, {19, 93}};
//    RawTouch5Mt11Bit<V29> generator(points);

//    env_.addSubstitutedDataToI2C(generator.getRawPacket());
//    startUpDaemon(false);

//    ASSERT_EQ(emptySize, logAdapter_->getPutData().size());
//}

TEST_F(I_MRL15862_LogdogTest, DISABLED_Button_Control_ENTER_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    int putCount = 6;

    RawButtonControl bcEnter(ButtonMask::BROWSE_ENTER);
    const RawIntType intType = RawIntType(IntType::INT_TYPE_BUTTON);

    addSubstDataWithType(intType.getRawPacket(), bcEnter.getRawPacket());
    startUpDaemon(true);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_BUTTON_CTRL, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::to_string(1), data[BROWSE_ENTER_POSITION]);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_Button_Control_SCREEN_OFF_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    int putCount = 6;

    RawButtonControl generator(ButtonMask::SCREEN_OFF);
    const RawIntType intType = RawIntType(IntType::INT_TYPE_BUTTON);

    addSubstDataWithType(intType.getRawPacket(), generator.getRawPacket());
    startUpDaemon(true);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_BUTTON_CTRL, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::to_string(1), data[SCREEN_OFF_POSITION]);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_Button_Control_MUTE_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    int putCount = 6;

    RawButtonControl generator(ButtonMask::MUTE);
    const RawIntType intType = RawIntType(IntType::INT_TYPE_BUTTON);

    addSubstDataWithType(intType.getRawPacket(), generator.getRawPacket());
    startUpDaemon(true);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_BUTTON_CTRL, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::to_string(1), data[MUTE_POSITION]);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_Button_Control_BROWSE_ENTER_SCREEN_OFF_MUTE_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    int putCount = 6;

    RawButtonControl generator(ButtonMask::BROWSE_ENTER | ButtonMask::SCREEN_OFF |
                               ButtonMask::MUTE);
    const RawIntType intType = RawIntType(IntType::INT_TYPE_BUTTON);

    addSubstDataWithType(intType.getRawPacket(), generator.getRawPacket());
    startUpDaemon(true);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_BUTTON_CTRL, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::to_string(1), data[BROWSE_ENTER_POSITION]);
    ASSERT_EQ(std::to_string(1), data[SCREEN_OFF_POSITION]);
    ASSERT_EQ(std::to_string(1), data[MUTE_POSITION]);
}

TEST_F(I_MRL15862_LogdogTest, DISABLED_Knob_control_correct_case)
{
    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    int putCount = 7;

    KnobInfo volumeInfo{14, KnobDirection::KNOB_DEC_POS};
    KnobInfo tuneInfo{21, KnobDirection::KNOB_INC_POS};

    RawKnobControl knobGenerator(volumeInfo, tuneInfo);
    const RawIntType intType = RawIntType(IntType::INT_TYPE_KNOB);

    addSubstDataWithType(intType.getRawPacket(), knobGenerator.getRawPacket());
    startUpDaemon(true);

    std::vector<std::string> data = logAdapter_->getPutData();

    ASSERT_EQ(MSG_TYPE_KNOB_CTRL, logAdapter_->getLogdogId());
    ASSERT_EQ(putCount, data.size());
    ASSERT_EQ(std::to_string(volumeInfo.rotationValue), data[VOLUME_VALUE_POSITION]);
    ASSERT_EQ(std::to_string(volumeInfo.knobDirection), data[VOLUME_DIRECTION_POSITION]);
    ASSERT_EQ(std::to_string(tuneInfo.rotationValue), data[TUNE_VALUE_POSITION]);
    ASSERT_EQ(std::to_string(tuneInfo.knobDirection), data[TUNE_DIRECTION_POSITION]);
}
