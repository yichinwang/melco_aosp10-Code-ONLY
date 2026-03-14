/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "dcsd_constants.h"
#include "lvds_serializer_writer.h"

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

const std::vector<I2CRegValue> rg{{
    {I2C_REGISTER_I2C_DEVICEID, 1},
    {I2C_REGISTER_GENERAL_CONFIGURATION, 2},
    {I2C_REGISTER_DES_ID, 3},
    {I2C_REGISTER_SLAVE_ID_0, 4},
    {I2C_REGISTER_SLAVE_ALIAS_0, 5},
    {I2C_REGISTER_GENERAL_STS, 6},
    {I2C_REGISTER_GPIO_0_CONFIG, 7},
    {I2C_REGISTER_BIST_CTRL, 8},
    {I2C_REGISTER_BCC_WATCHDOG_CTRL, 9},
    {I2C_REGISTER_TRANSMITTER_PORT_SELECT, 10},
    {I2C_REGISTER_DESERIALIZER_CAPS_1, 11},
    {I2C_REGISTER_EN_STAT_MACHINE, 12},
    {I2C_REGISTER_STATUS_STAT_MACHINE, 13},
    {I2C_REGISTER_DUAL_STS, 18},
    {I2C_REGISTER_DUAL_CTL1, 19},
    {I2C_REGISTER_TX_ID4, 20},
}};

const std::vector<I2CRegValue> rgEmpty;

class MockSerLogdogDataAdapter : public ILogdogDataAdapter {
public:
    MockSerLogdogDataAdapter()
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

class MockSerLogdogAdapter : public LogdogAdapterImpl {
public:
    MockSerLogdogAdapter(int functionId)
        : LogdogAdapterImpl(functionId)
        , logdogData_{std::make_shared<MockSerLogdogDataAdapter>()}
    {
    }
    int initialize() override { return 0; }
    int terminate() override { return 0; }
    int write(LogdogDataAdapterImpl&, const int) override { return 0; }

    std::string getLogData() { return logdogData_->getLogData(); }

    std::shared_ptr<ILogdogDataAdapter> createData(const int) override { return logdogData_; }

private:
    std::shared_ptr<MockSerLogdogDataAdapter> logdogData_;
};

class U_MRL19052_LvdsSerializerTest : public ::testing::Test {
public:
    U_MRL19052_LvdsSerializerTest()
        : logdogAdapter_{std::make_shared<MockSerLogdogAdapter>(DCSD_LOGDOG_ID)}
        , logdogAdapterSET_{std::make_shared<MockSerLogdogAdapter>(DCSD_LOGDOG_ID)}
    {
    }

protected:
    std::shared_ptr<MockSerLogdogAdapter> logdogAdapter_;
    std::shared_ptr<MockSerLogdogAdapter> logdogAdapterSET_;
};

TEST_F(U_MRL19052_LvdsSerializerTest, TestSerializer_OnInitialization)
{
    LVDSSerializerWriter* logger_ = new LVDSSerializerWriter(logdogAdapter_);
    logger_->onInitialization(rg);
    ASSERT_EQ("1:2:3:4:5:6:7:8:9:10:11:12:13:18:19:20:", logdogAdapter_->getLogData());
    EXPECT_NO_THROW(delete logger_);
}

TEST_F(U_MRL19052_LvdsSerializerTest, TestSerializer_OnStateChange)
{
    LVDSSerializerWriter logger_(logdogAdapter_);
    logger_.onInitialization(rg);
    logger_.onStateChanged(I2CRegValue{I2C_REGISTER_GENERAL_STS, 10});
    ASSERT_EQ("1:2:3:4:5:6:7:8:9:10:11:12:13:18:19:20:10:", logdogAdapter_->getLogData());
}

TEST_F(U_MRL19052_LvdsSerializerTest, TestSerializer_PointerLock)
{
    std::weak_ptr<MockSerLogdogAdapter> log = logdogAdapter_;
    std::shared_ptr<LVDSSerializerWriter> loggerSmart{new LVDSSerializerWriter(log)};
    logdogAdapter_.reset();
    loggerSmart->onInitialization(rg);
    ASSERT_EQ(logdogAdapter_, nullptr);
}

TEST(U_MRL19052_LvdsSerializer, TestSerializer_Destructor)
{
    std::weak_ptr<MockSerLogdogAdapter> log;
    LVDSSerializerWriter* logger = new LVDSSerializerWriter(log);
    EXPECT_NO_THROW(delete logger);
    LVDSSerializerWriter logger2{log};
    logger2.~LVDSSerializerWriter();
}
