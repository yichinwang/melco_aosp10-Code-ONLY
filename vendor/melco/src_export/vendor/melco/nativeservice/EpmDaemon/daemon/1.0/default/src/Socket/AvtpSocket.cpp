/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvtpSocket.h"
#include "AvtpHeader.h"

#include "Defs.h"
#include "EpmdLog.h"

#include <errno.h>
#include <poll.h>
#include <unistd.h>

#include <net/if.h>

#include <netinet/in.h>
#include <sys/eventfd.h>
#include <sys/socket.h>

#include <linux/filter.h>

#include <byteswap.h>

#define MAC_START(x) ((uint32_t)(x[0] << 8 | x[1]))
#define MAC_END(x) ((uint32_t)(x[2] << 24 | x[3] << 16 | x[4] << 8 | x[5]))

// clang-format off
#define HU_MAC_VAL {0xec, 0xfa, 0x03, 0x00, 0x87, 0x11}
#define EP_MAC_VAL {0x1e, 0x13, 0x7d, 0x05, 0x03, 0x65}
// clang-format on

static constexpr int INVALID = -1;
static constexpr int MAX_PACKET_SIZE = 4096;
static constexpr size_t MAC_LEN = 6;

static constexpr uint16_t ETHER_TYPE_AVTP = 0x22f0U;

static const ether_header ETHER_HEADER = {
    .ether_shost = HU_MAC_VAL,
    .ether_dhost = EP_MAC_VAL,
    .ether_type = bswap_16(ETHER_TYPE_AVTP),
};

static constexpr uint8_t HU_MAC[] = HU_MAC_VAL;
static constexpr uint8_t EP_MAC[] = EP_MAC_VAL;

static sock_filter bpf_code[] = {
    // clang-format off
    BPF_STMT(BPF_LD|BPF_W|BPF_ABS, 8), // load last 4 bytes (word) of the source MAC
    BPF_JUMP(BPF_JMP|BPF_JEQ|BPF_K, MAC_END(EP_MAC), 0, 7), // compare last 4 bytes with the end of MAC
    BPF_STMT(BPF_LD|BPF_H|BPF_ABS, 6), // load first 2 bytes (half-word) of the source MAC
    BPF_JUMP(BPF_JMP|BPF_JEQ|BPF_K, MAC_START(EP_MAC), 0, 5), // compare first 2 bytes with the start of MAC
    BPF_STMT(BPF_LD|BPF_W|BPF_ABS, 2), // load last 4 bytes (word) of the destination MAC
    BPF_JUMP(BPF_JMP|BPF_JEQ|BPF_K, MAC_END(HU_MAC), 0, 3), // compare last 4 bytes with the end of MAC
    BPF_STMT(BPF_LD|BPF_H|BPF_ABS, 0), // load first 2 bytes (half-word) of the destination MAC
    BPF_JUMP(BPF_JMP|BPF_JEQ|BPF_K, MAC_START(HU_MAC), 0, 1), // compare first 2 bytes with the start of MAC
    BPF_STMT(BPF_RET|BPF_K, 0x00040000), // success - return max ethernet packet size to copy
    BPF_STMT(BPF_RET|BPF_K, 0), // fail - zero bytes shall be copied
    // clang-format on
};

static constexpr sock_fprog bpf_prog = {
    .len = sizeof(bpf_code) / sizeof(bpf_code[0]),
    .filter = bpf_code,
};

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr AvtpHeader AVTP_HEADER = {
    .subType = 0xFB,
    .idVer = 0x0,
    .statusLength = 0,
    .targetGuid = bswap_64(0x1e137d0503650000),
};

AvtpSocket::AvtpSocket()
    : mSocketFd{INVALID}
    , mStopFd{INVALID}
{
    mSocketAddr.sll_ifindex = INVALID;
    mSocketAddr.sll_halen = ETH_ALEN;
    memcpy(mSocketAddr.sll_addr, EP_MAC, MAC_LEN);
}

bool AvtpSocket::connect(const std::string& interface)
{
    mSocketFd = socket(AF_PACKET, SOCK_RAW, htons(ETHER_TYPE_AVTP));

    if (mSocketFd == INVALID) {
        MLOGW(LogId::AvtpSocket_cannotOpenSocket, errno, strerror(errno));
        return false;
    }

    ifreq ifr = {};

    interface.copy(ifr.ifr_name, interface.size());

    int ret = setsockopt(mSocketFd, SOL_SOCKET, SO_BINDTODEVICE, &ifr, sizeof(ifr));

    if (ret < 0) {
        MLOGW(LogId::AvtpSocket_cannotBind, errno, strerror(errno));

        disconnect();
        return false;
    }

    ret = setsockopt(mSocketFd, SOL_SOCKET, SO_ATTACH_FILTER, &bpf_prog, sizeof(bpf_prog));

    if (ret < 0) {
        MLOGW(LogId::AvtpSocket_cannotAttachBpfProgram, errno, strerror(errno));

        disconnect();
        return false;
    }

    ifr = {};

    interface.copy(ifr.ifr_name, interface.size());

    ret = ioctl(mSocketFd, SIOCGIFINDEX, &ifr);

    if (ret < 0) {
        MLOGW(LogId::AvtpSocket_cannotGetInterfaceIndex, errno, strerror(errno));

        disconnect();
        return false;
    }

    mSocketAddr.sll_ifindex = ifr.ifr_ifindex;

    mStopFd = eventfd(0U, 0);

    return true;
}

void AvtpSocket::disconnect()
{
    const uint64_t stopFlag = 1U;
    write(mStopFd, &stopFlag, sizeof(uint64_t));

    close(mStopFd);
    mStopFd = INVALID;
    close(mSocketFd);
    mSocketFd = INVALID;
    mSocketAddr.sll_ifindex = INVALID;
}

bool AvtpSocket::valid() const { return mSocketFd > INVALID; }

bool AvtpSocket::waitForRead() const
{
    pollfd fds[2];

    fds[0].fd = mSocketFd;
    fds[0].events = POLLIN;
    fds[0].revents = 0;

    fds[1].fd = mStopFd;
    fds[1].events = POLLIN;
    fds[1].revents = 0;

    const auto pollResult = poll(fds, 2U, -1);

    bool result = false;
    if (pollResult == -1) {
        MLOGW(LogId::AvtpSocket_pollError);
    }
    else {
        if (fds[0].revents & POLLIN) {
            result = true;
        }
        else {
            MLOGW(LogId::AvtpSocket_stopTriggered);
        }
    }

    return result;
}

std::vector<uint8_t> AvtpSocket::recv() const
{
    const size_t maxChunkSize = 1024U;
    uint8_t buffer[maxChunkSize] = {0};
    ssize_t totalBytesRead = 0;
    std::vector<uint8_t> receivedData = {};

    if (!waitForRead()) {
        return receivedData;
    }

    ssize_t bytes_read = ::recv(mSocketFd, buffer, maxChunkSize, 0);
    if (bytes_read > 0) {
        totalBytesRead += bytes_read;
        receivedData.insert(std::cend(receivedData), buffer, buffer + bytes_read);

        while (bytes_read == maxChunkSize) {
            bytes_read = ::recv(mSocketFd, buffer, maxChunkSize, MSG_DONTWAIT);
            totalBytesRead += bytes_read;

            if (totalBytesRead > MAX_PACKET_SIZE) {
                MLOGW(LogId::AvtpSocket_largePacketSize, totalBytesRead);
                return {};
            }

            if (bytes_read > 0) {
                receivedData.insert(std::cend(receivedData), buffer, buffer + bytes_read);
            }
        }
    }

    // If the size of the received data is less than sizeof(ether_header) + sizeof(AvtpHeader) + 1
    // byte of data, received packet can be considered as invalid, so we return empty data vector
    // to the client.
    if (receivedData.size() < FULL_AVTP_HEADER_SIZE + 1U) {
        MLOGW(LogId::AvtpSocket_invalidPacket, receivedData.size());
        return {};
    }

    // Return received data without Ethernet header to the client
    std::vector<uint8_t> data(std::cbegin(receivedData) + sizeof(ether_header),
                              std::cend(receivedData));

    return data;
}

std::vector<uint8_t> prepareSendBuffer(const std::vector<uint8_t>& data)
{
    std::vector<uint8_t> sendBuffer;
    sendBuffer.reserve(FULL_AVTP_HEADER_SIZE + data.size());

    AvtpHeader avtpHeader{AVTP_HEADER};

    avtpHeader.statusLength = bswap_16(static_cast<uint16_t>(data.size()));

    const auto etherHeaderPtr = reinterpret_cast<const uint8_t*>(&ETHER_HEADER);
    const auto avtpHeaderPtr = reinterpret_cast<const uint8_t*>(&avtpHeader);

    sendBuffer.insert(std::cend(sendBuffer), etherHeaderPtr, etherHeaderPtr + sizeof(ether_header));
    sendBuffer.insert(std::cend(sendBuffer), avtpHeaderPtr, avtpHeaderPtr + sizeof(AvtpHeader));
    sendBuffer.insert(std::cend(sendBuffer), std::cbegin(data), std::cend(data));

    return sendBuffer;
}

bool AvtpSocket::send(const std::vector<uint8_t>& data) const
{
    bool result = false;

    if (valid()) {
        const auto sendBuffer = prepareSendBuffer(data);
        const auto bufferSize = sendBuffer.size();

        const auto ret =
            sendto(mSocketFd, sendBuffer.data(), bufferSize, 0,
                   reinterpret_cast<const sockaddr*>(&mSocketAddr), sizeof(struct sockaddr_ll));

        if (ret == static_cast<long>(bufferSize)) {
            result = true;
        }
        else {
            MLOGW(LogId::AvtpSocket_send_sendError, ret, errno, strerror(errno));
        }
    }
    else {
        MLOGW(LogId::AvtpSocket_send_invalidSocket);
    }

    return result;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
