/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "MockCertVerifier.h"
#include "MockConfigReader.h"
#include "MelcoCertProviderImpl.h"

#include "MelcoCertProviderTypes.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::ByMove;
using ::testing::DoAll;
using ::testing::_;

class MelcoCertProviderImplTest: public ::testing::Test
{
public:
    MelcoCertProviderImplTest()
    {
    }

    ~MelcoCertProviderImplTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

TEST_F(MelcoCertProviderImplTest, initNormalFlowTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    EXPECT_EQ(true, certProviderImpl.init(ConfigType::FOTA_MCPU));
}

TEST_F(MelcoCertProviderImplTest, configReaderInitFailedTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(false));

    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    EXPECT_EQ(false, certProviderImpl.init(ConfigType::FOTA_MCPU));
}

TEST_F(MelcoCertProviderImplTest, certVerifierInitFailedTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader,init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(false));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    EXPECT_EQ(false, certProviderImpl.init(ConfigType::FOTA_MCPU));
}

TEST_F(MelcoCertProviderImplTest, verifyCertNormalFlowTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockConfigReader,getIssuerName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(*mockConfigReader,getSubjectName()) .WillRepeatedly(Return(""));

    EXPECT_CALL(*mockCertVerifier,setCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyIssuerName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifySubjectName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    std::vector<uint8_t> cert;
    certProviderImpl.init(ConfigType::FOTA_MCPU);
    EXPECT_EQ(CertificateProcessingResult::OK,
              certProviderImpl.verifyCertificateUsingOEMChain(cert));
}

TEST_F(MelcoCertProviderImplTest, issuerNameInvalidTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockConfigReader,getIssuerName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(*mockConfigReader,getSubjectName()) .WillRepeatedly(Return(""));

    EXPECT_CALL(*mockCertVerifier,setCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyIssuerName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::ISSUER_NAME_INVALID));
    EXPECT_CALL(*mockCertVerifier,verifySubjectName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    std::vector<uint8_t> cert;
    certProviderImpl.init(ConfigType::FOTA_MCPU);
    EXPECT_EQ(CertificateProcessingResult::ISSUER_NAME_INVALID,
              certProviderImpl.verifyCertificateUsingOEMChain(cert));
}

TEST_F(MelcoCertProviderImplTest, subjectNameInvalidTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockConfigReader,getIssuerName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(*mockConfigReader,getSubjectName()) .WillRepeatedly(Return(""));

    EXPECT_CALL(*mockCertVerifier,setCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyIssuerName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifySubjectName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::SUBJECT_NAME_INVALID));
    EXPECT_CALL(*mockCertVerifier,verifyCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    std::vector<uint8_t> cert;
    certProviderImpl.init(ConfigType::FOTA_MCPU);
    EXPECT_EQ(CertificateProcessingResult::SUBJECT_NAME_INVALID,
              certProviderImpl.verifyCertificateUsingOEMChain(cert));
}

TEST_F(MelcoCertProviderImplTest, verifyCertFailedTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockConfigReader,getIssuerName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(*mockConfigReader,getSubjectName()) .WillRepeatedly(Return(""));

    EXPECT_CALL(*mockCertVerifier,setCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyIssuerName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifySubjectName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::ERR_CERT_REVOKED));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    std::vector<uint8_t> cert;
    certProviderImpl.init(ConfigType::FOTA_MCPU);
    EXPECT_EQ(CertificateProcessingResult::ERR_CERT_REVOKED,
              certProviderImpl.verifyCertificateUsingOEMChain(cert));
}

TEST_F(MelcoCertProviderImplTest, mcpProperlyNotInitializedTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockConfigReader,getIssuerName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(*mockConfigReader,getSubjectName()) .WillRepeatedly(Return(""));

    EXPECT_CALL(*mockCertVerifier,setCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyIssuerName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifySubjectName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    std::vector<uint8_t> cert;
    certProviderImpl.init(ConfigType::FOTA_MCPU);
    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certProviderImpl.verifyCertificateUsingOEMChain(cert));
}

TEST_F(MelcoCertProviderImplTest, setCertificateFailedTest)
{
    std::unique_ptr<MockCertVerifier> mockCertVerifier = std::make_unique<MockCertVerifier>();
    std::unique_ptr<MockConfigReader> mockConfigReader = std::make_unique<MockConfigReader>();

    EXPECT_CALL(*mockConfigReader, init(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCertVerifier, init(_)) .WillRepeatedly(Return(true));

    EXPECT_CALL(*mockConfigReader,getIssuerName()) .WillRepeatedly(Return(""));
    EXPECT_CALL(*mockConfigReader,getSubjectName()) .WillRepeatedly(Return(""));

    EXPECT_CALL(*mockCertVerifier,setCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::ERR_CERT_REJECTED));
    EXPECT_CALL(*mockCertVerifier,verifyIssuerName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifySubjectName(_,_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCertVerifier,verifyCertificate(_)) .WillRepeatedly(
                Return(CertificateProcessingResult::OK));

    MelcoCertProviderImpl certProviderImpl(std::move(mockCertVerifier),
                                           std::move(mockConfigReader));

    std::vector<uint8_t> cert;
    certProviderImpl.init(ConfigType::FOTA_MCPU);
    EXPECT_EQ(CertificateProcessingResult::ERR_CERT_REJECTED,
              certProviderImpl.verifyCertificateUsingOEMChain(cert));
}

}
}
}
}
