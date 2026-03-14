/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "MockEncryptorFactory.h"
#include "MockDecryptorFactory.h"
#include "LogEncryptionImpl.h"
#include "MockEncryptor.h"
#include "MockSecret.h"
#include "MockFileReader.h"
#include "MockFileWriter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::ByMove;
using ::testing::DoAll;
using ::testing::_;

class LogEncryptionImplTest: public ::testing::Test
{
public:
    LogEncryptionImplTest()
    {
    }

    ~LogEncryptionImplTest()
    {
    }

    void SetUp()
    {
        mockAsymmetricSecret = std::make_unique<MockSecret>();
        mockAsymmetricEncryptor = std::make_unique<MockEncryptor>();
        mockSymmetricSecret = std::make_unique<MockSecret>();
        mockSymmetricEncryptor = std::make_unique<MockEncryptor>();
        mockAsymmetricDecSecret = std::make_unique<MockSecret>();
        mockAsymmetricDecryptor = std::make_unique<MockEncryptor>();
    }

    void TearDown()
    {
    }

    std::vector<uint8_t> encText;
    MockFileWriter mockFileWriter;
    MockFileReader mockFileReader;
    MockEncryptorFactory mockAsymmetricEncryptorFactory;
    MockEncryptorFactory mockSymmetricEncryptorFactory;
    MockDecryptorFactory mockAsymmetricDecryptorFactory;

    std::unique_ptr<MockSecret> mockAsymmetricSecret;
    std::unique_ptr<MockEncryptor> mockAsymmetricEncryptor;
    std::unique_ptr<MockSecret> mockSymmetricSecret;
    std::unique_ptr<MockEncryptor> mockSymmetricEncryptor;
    std::unique_ptr<MockSecret> mockAsymmetricDecSecret;
    std::unique_ptr<MockEncryptor> mockAsymmetricDecryptor;

    void setupFactoryMethods(std::unique_ptr<MockSecret> asymmetricSecret,
                             std::unique_ptr<MockEncryptor> asymmetricEncryptor,
                             std::unique_ptr<MockSecret> symmetricSecret,
                             std::unique_ptr<MockEncryptor> symmetricEncryptor,
                             std::unique_ptr<MockSecret> asymmetricDecSecret,
                             std::unique_ptr<MockEncryptor> asymmetricDecryptor)
    {
        EXPECT_CALL(mockAsymmetricEncryptorFactory, getSecret())
                    .WillOnce(Return(ByMove(std::move(asymmetricSecret))));
        EXPECT_CALL(mockAsymmetricEncryptorFactory, getCryptoOperation())
                    .WillOnce(Return(ByMove(std::move(asymmetricEncryptor))));
        EXPECT_CALL(mockSymmetricEncryptorFactory, getSecret())
                    .WillOnce(Return(ByMove(std::move(symmetricSecret))));
        EXPECT_CALL(mockSymmetricEncryptorFactory, getCryptoOperation())
                    .WillOnce(Return(ByMove(std::move(symmetricEncryptor))));
        EXPECT_CALL(mockAsymmetricDecryptorFactory, getSecret())
                    .WillOnce(Return(ByMove(std::move(asymmetricDecSecret))));
        EXPECT_CALL(mockAsymmetricDecryptorFactory, getCryptoOperation())
                    .WillOnce(Return(ByMove(std::move(asymmetricDecryptor))));
    }
};

TEST_F(LogEncryptionImplTest, getSymmetricSecretNormalFlowTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    std::vector<uint8_t> iv;
    EncryptError res = logencimpl.getSymmetricSecret(key, iv);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, getSymmetricSecretEmptyKeyTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>()));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    std::vector<uint8_t> iv;
    EncryptError res = logencimpl.getSymmetricSecret(key, iv);
    EXPECT_EQ(EncryptError::SYM_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, getSymmetricSecretEmptyIvTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>()));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    std::vector<uint8_t> iv;
    EncryptError res = logencimpl.getSymmetricSecret(key, iv);
    EXPECT_EQ(EncryptError::SYM_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricBeginNormalFlowTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricBegin(std::vector<uint8_t>(10,10),
                                                 std::vector<uint8_t>(10,10));
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, symmetricBeginErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricBegin(std::vector<uint8_t>(10,10),
                                                 std::vector<uint8_t>(10,10));
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricUpdateNormalFlowTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricUpdate(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, symmetricUpdateOfstreamOpenErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(false));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricUpdate(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::OPEN_FILE_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricUpdateIfstreamOpenErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(false));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricUpdate(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::OPEN_FILE_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricUpdateUpdateErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricUpdate(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricUpdateWriteErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(10));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricUpdate(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::WRITE_LOG_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricFinishNormalFlowTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, symmetricFinishOfstreamOpenErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(false));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::OPEN_FILE_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricFinishErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, symmetricFinishWriteErrorTest)
{
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(25));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.symmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::WRITE_LOG_ERROR, res);
}

TEST_F(LogEncryptionImplTest, getAsymmetricSecretNormalFlowTest)
{
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res = logencimpl.getAsymmetricSecret(key);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, getAsymmetricSecretEmptyKeyTest)
{
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>()));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res = logencimpl.getAsymmetricSecret(key);
    EXPECT_EQ(EncryptError::ASYM_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricBeginNormalFlowTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key (10,10);
    EncryptError res = logencimpl.asymmetricBegin(key);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, asymmetricBeginErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key (10,10);
    EncryptError res = logencimpl.asymmetricBegin(key);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricUpdateNormalFlowTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricUpdate(encText, mockFileWriter);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, asymmetricUpdateOfstreamOpenErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(false));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricUpdate(encText, mockFileWriter);
    EXPECT_EQ(EncryptError::OPEN_FILE_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricUpdateErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricUpdate(encText, mockFileWriter);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricUpdateWriteErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, abort()) .WillRepeatedly(Return());

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricUpdate(encText, mockFileWriter);
    EXPECT_EQ(EncryptError::WRITE_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricFinishNormalFlowTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, asymmetricFinishOfstreamOpenErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(false));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::OPEN_FILE_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricFinishErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricFinishWriteErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText))
                .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(25));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricFinish(mockFileWriter);
    EXPECT_EQ(EncryptError::WRITE_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogNfTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.encryptLog(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, encryptLogGetSymmetricSecretErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>()));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.encryptLog(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::SYM_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogSymmetricBeginErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.encryptLog(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogSymmetricUpdateErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillRepeatedly(Return(10));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.encryptLog(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogSymmetricFinishErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.encryptLog(mockFileReader, mockFileWriter);
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptKeyNfTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res =logencimpl.encryptKey(mockFileWriter, key);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, encryptKeyGetAsymmetricSecretErrorTest)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .Times(0);
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .Times(0);

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .Times(0);
    EXPECT_CALL(mockFileWriter, getFileName()) .Times(0);
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .Times(0);

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res =logencimpl.encryptKey(mockFileWriter, key);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptKeyAsymmetricBeginTestError)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res =logencimpl.encryptKey(mockFileWriter, key);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptKeyAsymmetricUpdateTestError)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res =logencimpl.encryptKey(mockFileWriter, key);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptKeyAsymmetricFinishTestError)
{
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key;
    EncryptError res =logencimpl.encryptKey(mockFileWriter, key);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogFileNfTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10, 10)));
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockAsymmetricDecryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricDecryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricDecryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileWriter, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileWriter, closeFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return("test.key"));
    EXPECT_CALL(mockFileReader, getSize()) .WillRepeatedly(Return(1));
    EXPECT_CALL(mockFileReader, readData(_,1)) .WillRepeatedly(Return(1));
    EXPECT_CALL(mockFileReader, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, closeFile()) .WillRepeatedly(Return());

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.encryptLogFile(mockFileReader, mockFileWriter, mockFileWriter, mockFileReader);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, encryptLogFileEncLogErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10, 10)));
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileWriter, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileWriter, closeFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));
    EXPECT_CALL(mockFileReader, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, closeFile()) .WillRepeatedly(Return());

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.encryptLogFile(mockFileReader, mockFileWriter, mockFileWriter, mockFileReader);
    EXPECT_EQ(EncryptError::SYM_ENC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogFileEncKeyErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10, 10)));
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileWriter, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileWriter, closeFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));
    EXPECT_CALL(mockFileReader, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, closeFile()) .WillRepeatedly(Return());

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.encryptLogFile(mockFileReader, mockFileWriter, mockFileWriter, mockFileReader);
    EXPECT_EQ(EncryptError::ASYM_ENC_ERROR, res);
}
TEST_F(LogEncryptionImplTest, encryptLogFileGetEncKeyErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>()));
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .Times(0);
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_)) .Times(0);
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .Times(0);

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileWriter, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileWriter, closeFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));
    EXPECT_CALL(mockFileReader, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, closeFile()) .WillRepeatedly(Return());

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.encryptLogFile(mockFileReader, mockFileWriter, mockFileWriter, mockFileReader);
    EXPECT_EQ(EncryptError::ASYM_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, encryptLogFileDecKeyErrorTest)
{
    EXPECT_CALL(*mockSymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricSecret, getIv()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10,10)));
    EXPECT_CALL(*mockSymmetricEncryptor, begin(_, _)) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, readData(_,_)) .WillOnce(Return(10)) .WillOnce(Return(0));
    EXPECT_CALL(*mockSymmetricEncryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockSymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricSecret, getKey()) .WillRepeatedly(
                Return(std::vector<uint8_t>(10, 10)));
    EXPECT_CALL(*mockAsymmetricEncryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, update(_,_))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricEncryptor, finish(encText)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockAsymmetricDecryptor, begin(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricDecryptor, update(_,_)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileWriter, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileWriter, getFileName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(mockFileWriter, writeData(_,_)) .WillRepeatedly(Return(encText.size()));
    EXPECT_CALL(mockFileWriter, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileWriter, closeFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return("test.key"));
    EXPECT_CALL(mockFileReader, getSize()) .WillRepeatedly(Return(1));
    EXPECT_CALL(mockFileReader, readData(_,1)) .WillRepeatedly(Return(1));
    EXPECT_CALL(mockFileReader, openFile()) .WillRepeatedly(Return());
    EXPECT_CALL(mockFileReader, closeFile()) .WillRepeatedly(Return());

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.encryptLogFile(mockFileReader, mockFileWriter, mockFileWriter, mockFileReader);
    EXPECT_EQ(EncryptError::ASYM_DEC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecFinishNfTest)
{
    EXPECT_CALL(*mockAsymmetricDecryptor, finish(encText)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.asymmetricDecFinish();
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecFinishErrorTest)
{
    EXPECT_CALL(*mockAsymmetricDecryptor, finish(encText)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res =logencimpl.asymmetricDecFinish();
    EXPECT_EQ(EncryptError::ASYM_DEC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecBeginNfTest)
{
    EXPECT_CALL(*mockAsymmetricDecryptor, begin(_,_)) .WillRepeatedly(Return(true));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key (10,10);
    EncryptError res =logencimpl.asymmetricDecBegin(key);
    EXPECT_EQ(EncryptError::OK, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecBeginErrorTest)
{
    EXPECT_CALL(*mockAsymmetricDecryptor, begin(_,_)) .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    std::vector<uint8_t> key (10,10);
    EncryptError res =logencimpl.asymmetricDecBegin(key);
    EXPECT_EQ(EncryptError::ASYM_DEC_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecUpdateIfstreamOpenErrorTest)
{
    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(false));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return(""));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricDecUpdate(mockFileReader);
    EXPECT_EQ(EncryptError::OPEN_FILE_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecUpdateIfstreamReadErrorTest)
{
    EXPECT_CALL(*mockAsymmetricDecryptor, update(_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockAsymmetricDecryptor, abort()) .WillRepeatedly(Return());

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return("test.key"));
    EXPECT_CALL(mockFileReader, getSize()) .WillRepeatedly(Return(0));
    EXPECT_CALL(mockFileReader, readData(_, 1)) .WillRepeatedly(Return(1));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricDecUpdate(mockFileReader);
    EXPECT_EQ(EncryptError::READ_KEY_ERROR, res);
}

TEST_F(LogEncryptionImplTest, asymmetricDecUpdateErrorTest)
{
    EXPECT_CALL(*mockAsymmetricDecryptor, update(_,_))
                .WillRepeatedly(Return(false));

    setupFactoryMethods(std::move(mockAsymmetricSecret), std::move(mockAsymmetricEncryptor),
                        std::move(mockSymmetricSecret), std::move(mockSymmetricEncryptor),
                        std::move(mockAsymmetricDecSecret), std::move(mockAsymmetricDecryptor));

    EXPECT_CALL(mockFileReader, isOpen()) .WillRepeatedly(Return(true));
    EXPECT_CALL(mockFileReader, getFileName()) .WillRepeatedly(Return("test.key"));
    EXPECT_CALL(mockFileReader, getSize()) .WillRepeatedly(Return(1));
    EXPECT_CALL(mockFileReader, readData(_, 1)) .WillRepeatedly(Return(1));

    LogEncryptionImpl logencimpl(mockAsymmetricEncryptorFactory, mockSymmetricEncryptorFactory,
                                    mockAsymmetricDecryptorFactory);

    EncryptError res = logencimpl.asymmetricDecUpdate(mockFileReader);
    EXPECT_EQ(EncryptError::ASYM_DEC_ERROR, res);
}

}
}
}
}
