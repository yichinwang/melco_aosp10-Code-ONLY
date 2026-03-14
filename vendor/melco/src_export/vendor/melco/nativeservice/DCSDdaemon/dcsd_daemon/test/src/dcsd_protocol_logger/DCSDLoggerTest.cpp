/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_logger.h"
#include "dcsdproto_constants.h"
#include "logdog_adapter.h"
#include "logdog_data_adapter.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

class MockLogdogDataAdapter : public ILogdogDataAdapter {
public:
    MockLogdogDataAdapter()
        : data_{}
    {
    }

    ILogdogDataAdapter& put(const uint64_t content) override
    {
        return appendLogData<uint64_t>(content);
    }
    ILogdogDataAdapter& put(const int content) override { return appendLogData<int>(content); }
    ILogdogDataAdapter& put(const unsigned int content) override
    {
        return appendLogData<unsigned int>(content);
    }
    ILogdogDataAdapter& put(const short content) override { return appendLogData<short>(content); }
    ILogdogDataAdapter& put(const unsigned short content) override
    {
        return appendLogData<unsigned short>(content);
    }
    ILogdogDataAdapter& put(const char content) override { return appendLogData<char>(content); }
    ILogdogDataAdapter& put(const unsigned char content) override
    {
        return appendLogData<unsigned char>(content);
    }
    ILogdogDataAdapter& put(const double content) override
    {
        return appendLogData<double>(content);
    }
    ILogdogDataAdapter& put(const float content) override { return appendLogData<float>(content); }
    ILogdogDataAdapter& put(const bool content) override { return appendLogData<bool>(content); }
    ILogdogDataAdapter& put(const int, const std::string& content) override
    {
        data_.append(content);
        return *this;
    }

    int write(const int) override { return 0; }
    std::string getLogData() { return data_; }
    void clearLogData() { data_.clear(); }

private:
    template <typename T>
    ILogdogDataAdapter& appendLogData(T data)
    {
        data_.append(std::to_string(data)).append(":");
        return *this;
    }

private:
    std::string data_;
};

class MockLogdogAdapter : public ILogdogAdapter {
public:
    MockLogdogAdapter(std::shared_ptr<ILogdogDataAdapter> dataAdapter)
        : logdogData_{dataAdapter}
    {
    }

    int initialize() override { return 0; }
    int terminate() override { return 0; }
    std::shared_ptr<ILogdogDataAdapter> createData(const int) override { return logdogData_; }

private:
    std::shared_ptr<ILogdogDataAdapter> logdogData_;
};

class U_MRL18998_DcsdLoggerTest : public ::testing::Test {
public:
    U_MRL18998_DcsdLoggerTest()
        : dataAdapter_{std::make_shared<MockLogdogDataAdapter>()}
        , logdogAdapter_{std::make_shared<MockLogdogAdapter>(dataAdapter_)}
        , emptyEvent_{}
    {
    }

protected:
    void SetUp() override {}
    void TearDown() override {}

protected:
    std::shared_ptr<MockLogdogDataAdapter> dataAdapter_;
    std::shared_ptr<MockLogdogAdapter> logdogAdapter_;
    DcsdEvent emptyEvent_;
};

TEST_F(U_MRL18998_DcsdLoggerTest, TestLoggerNotificationV2P8)
{
    DcsdDescriptor desc{DCSD_10_25L_MT, "DCSD10.25Landscape5MT", 1919, 719};
    DcsdLogger logger{desc, logdogAdapter_, logdogAdapter_};
    ASSERT_EQ("10:1:1919:719:", dataAdapter_->getLogData());

    dataAdapter_->clearLogData();
    DcsdEvent event = {0xBEDA,
                       0x06,
                       {0x1C, 0x00, 0x26, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE,
                        0xF5, 0x00, 0xAA, 0x00, 0xBB},
                       0xE54C};
    logger.notify(event);
    ASSERT_EQ("48858:6:28:0:38:0:1470:1525:170:187:0:1470:1525:170:187:58700:",
              dataAdapter_->getLogData());

    dataAdapter_->clearLogData();
    event = {0xDEAD,
             0x07,
             {0x1C, 0x00, 0x26, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5,
              0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE,
              0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB},
             0xE54C};
    logger.notify(event);
    // clang-format off
    ASSERT_EQ("57005:7:28:0:38:0:1470:1525:170:187:0:1470:1525:170:187:0:1470:1525:170:187:0:1470:1525:170:187:0:1470:1525:170:187:58700:",
              dataAdapter_->getLogData());
    // clang-format on
}

TEST_F(U_MRL18998_DcsdLoggerTest, TestLoggerNotificationV2P9)
{
    DcsdDescriptor desc{DCSD_8_4L_MT, "DCSD8.4_Landscape5MT", 1023, 767, DCSD_PROTOCOL_V2P9};
    DcsdLogger logger{desc, logdogAdapter_, logdogAdapter_};
    ASSERT_EQ("3:2:1023:767:", dataAdapter_->getLogData());

    dataAdapter_->clearLogData();
    DcsdEvent event = {0xDEAD,
                       0x07,
                       {0x1C, 0x00, 0x26, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE,
                        0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00},
                       0xE54C};

    logger.notify(event);
    ASSERT_EQ("57005:7:28:0:38:1:1716:245:0:170:1211:1:1470:512:1:768:1716:0:245:170:58700:",
              dataAdapter_->getLogData());

    dataAdapter_->clearLogData();
    event = {0xDEAD, 0x20, {0x03, 0x00, 0x00, 0x00}, 0xE54C};
    logger.notify(event);
    ASSERT_EQ("57005:32:1:1:0:58700:", dataAdapter_->getLogData());

    dataAdapter_->clearLogData();
    logger.notify(emptyEvent_);
    ASSERT_EQ("", dataAdapter_->getLogData());
}

TEST_F(U_MRL18998_DcsdLoggerTest, TestLoggerInitWithNullLogAdapters)
{
    DcsdDescriptor desc{DCSD_10_25L_MT, "DCSD10.25Landscape5MT", 1919, 719};
    std::unique_ptr<DcsdLogger> logger(new DcsdLogger(desc, nullptr, nullptr));

    ASSERT_EQ("", dataAdapter_->getLogData());
    logger->notify(emptyEvent_);
    ASSERT_EQ("", dataAdapter_->getLogData());
}