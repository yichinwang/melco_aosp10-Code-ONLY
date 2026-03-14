/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "CertVerifierImpl.h"
#include "MockCtx.h"
#include "MockCertificate.h"
#include "MockCertificateChain.h"
#include "MockStore.h"
#include "MockCrlStack.h"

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

class CertVerifierImplTest: public ::testing::Test
{
public:
    CertVerifierImplTest()
    {
    }

    ~CertVerifierImplTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

TEST_F(CertVerifierImplTest, initNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(true));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    EXPECT_EQ(true, certVerifier.init(""));
}

TEST_F(CertVerifierImplTest, initFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(false));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    EXPECT_EQ(false, certVerifier.init(""));
}

TEST_F(CertVerifierImplTest, setCertificateNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    EXPECT_EQ(CertificateProcessingResult::OK, certVerifier.setCertificate(cert));
}

TEST_F(CertVerifierImplTest, setCertificateFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(false));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR, certVerifier.setCertificate(cert));
}

TEST_F(CertVerifierImplTest, verifyIssuerWrongStrCheckTypeTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getIssuerName()) .WillRepeatedly(Return("testIssuerName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifyIssuerName("testIssuerName", (StrCheckType)10));
}

TEST_F(CertVerifierImplTest, verifyIssuerNameStrCmpNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getIssuerName()) .WillRepeatedly(Return("testIssuerName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::OK,
              certVerifier.verifyIssuerName("testIssuerName", StrCheckType::STRING_COMPARE));
}

TEST_F(CertVerifierImplTest, verifyIssuerNameRegexpNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getIssuerName()) .WillRepeatedly(Return("testIssuerName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::OK,
              certVerifier.verifyIssuerName("testIssuerName", StrCheckType::REGEXP));
}

TEST_F(CertVerifierImplTest, verifyIssuerNameStrCmpFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getIssuerName()) .WillRepeatedly(Return("IssuerName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::ISSUER_NAME_INVALID,
              certVerifier.verifyIssuerName("testIssuerName", StrCheckType::STRING_COMPARE));
}

TEST_F(CertVerifierImplTest, verifyIssuerNameRegexpFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getIssuerName()) .WillRepeatedly(Return("IssuerName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::ISSUER_NAME_INVALID,
              certVerifier.verifyIssuerName("testIssuerName", StrCheckType::REGEXP));
}

TEST_F(CertVerifierImplTest, verifyIssuerSetCertFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockCert, getIssuerName()) .WillRepeatedly(Return("IssuerName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifyIssuerName("testIssuerName", StrCheckType::REGEXP));
}

TEST_F(CertVerifierImplTest, verifySubjectNameWrongStrCheckTypeTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getSubjectName()) .WillRepeatedly(Return("testSubjectName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifySubjectName("testSubjectName", (StrCheckType)10));
}

TEST_F(CertVerifierImplTest, verifySubjectNameStrCmpNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getSubjectName()) .WillRepeatedly(Return("testSubjectName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::OK,
              certVerifier.verifySubjectName("testSubjectName", StrCheckType::STRING_COMPARE));
}

TEST_F(CertVerifierImplTest, verifySubjectNameRegexpNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getSubjectName()) .WillRepeatedly(Return("testSubjectName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::OK,
              certVerifier.verifySubjectName("testSubjectName", StrCheckType::REGEXP));
}

TEST_F(CertVerifierImplTest, verifySubjectNameStrCmpFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getSubjectName()) .WillRepeatedly(Return("SubjectName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::SUBJECT_NAME_INVALID,
              certVerifier.verifySubjectName("testIssuerName", StrCheckType::STRING_COMPARE));
}

TEST_F(CertVerifierImplTest, verifySubjectNameRegexpFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCert, getSubjectName()) .WillRepeatedly(Return("SubjectName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::SUBJECT_NAME_INVALID,
              certVerifier.verifySubjectName("testSubjectName", StrCheckType::REGEXP));
}

TEST_F(CertVerifierImplTest, verifySubjectSetCertFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockCert, getSubjectName()) .WillRepeatedly(Return("SubjectName"));
    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifySubjectName("testSubjectName", StrCheckType::REGEXP));
}

TEST_F(CertVerifierImplTest, verifyCertificateNormalFlowTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, enableCheckCrlFlag()) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, init(_,_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, verify()) .WillRepeatedly(Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCtx, cleanup());

    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;

    certVerifier.init("");
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::OK,
              certVerifier.verifyCertificate(CertRevocCheckType::CRL_CHECK_STORAGE));
}

TEST_F(CertVerifierImplTest, verifyCertificateCertNotSetTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, enableCheckCrlFlag()) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, init(_,_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, verify()) .WillRepeatedly(Return(CertificateProcessingResult::OK));

    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;

    certVerifier.init("");
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifyCertificate(CertRevocCheckType::CRL_CHECK_STORAGE));
}


TEST_F(CertVerifierImplTest, verifyCertStoreNotLoadedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockStore, enableCheckCrlFlag()) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, init(_,_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, verify()) .WillRepeatedly(Return(CertificateProcessingResult::OK));

    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;

    certVerifier.init("");
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifyCertificate(CertRevocCheckType::CRL_CHECK_STORAGE));
}

TEST_F(CertVerifierImplTest, verifyCertEnableCheckCrlFlagFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, enableCheckCrlFlag()) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockCtx, init(_,_,_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, verify()) .WillRepeatedly(Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCtx, cleanup());

    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;

    certVerifier.init("");
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifyCertificate(CertRevocCheckType::CRL_CHECK_STORAGE));
}

TEST_F(CertVerifierImplTest, verifyCertInitFailedTest)
{
    std::unique_ptr<MockCtx> mockCtx = std::make_unique<MockCtx>();
    std::unique_ptr<MockStore> mockStore = std::make_unique<MockStore>();
    std::unique_ptr<MockCertificate> mockCert = std::make_unique<MockCertificate>();
    std::unique_ptr<MockCertificateChain> mockCertChain = std::make_unique<MockCertificateChain>();
    std::unique_ptr<MockCrlStack> mockCrlStack = std::make_unique<MockCrlStack>();

    EXPECT_CALL(*mockCert, setCertificate(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockStore, loadCertStore(_)) .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockCtx, init(_,_,_)) .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockCtx, verify()) .WillRepeatedly(Return(CertificateProcessingResult::OK));
    EXPECT_CALL(*mockCtx, cleanup());

    CertVerifierImpl certVerifier(std::move(mockCtx), std::move(mockStore), std::move(mockCert),
                                  std::move(mockCertChain), std::move(mockCrlStack));
    std::vector<uint8_t> cert;

    certVerifier.init("");
    certVerifier.setCertificate(cert);

    EXPECT_EQ(CertificateProcessingResult::INTERNAL_ERROR,
              certVerifier.verifyCertificate(CertRevocCheckType::CRL_CHECK_DISABLE));
}

}
}
}
}
