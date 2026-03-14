/////////////////////////////////////////////////////////////////
/// Copyright (C) 2022- ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     iproute.c
/// @brief
/// @details
/// @version 1.0
/// @author  haojing
/// @date    2022-04-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2022-04-12               haojing         Create.
/////////////////////////////////////////////////////////////////
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <syslog.h>
#include <errno.h>
#include <fcntl.h>
#include <string.h>
#include <net/if.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <net/if_arp.h>
#include <time.h>
#include "HashList.h"
#include <sys/uio.h>
#include "iproute.h"

#ifndef SOL_NETLINK
#define SOL_NETLINK 270
#endif

#ifndef MIN
#define MIN(A, B) ((A) < (B) ? (A) : (B))
#endif

#define MAXSIZE 1024

int buf = 1024 * 1024;

struct cache {
    struct pointer index_hash;
    struct pointer name_hash;
    unsigned    flags;
    unsigned    index;
    unsigned short    type;
    char        name[IFNAMSIZ];
};

static struct header s_index_head[MAXSIZE];
static struct header s_name_head[MAXSIZE];

// add nlms attribute
int add_attribute_u32(struct nlmsghdr *nlms, int maxlen, int type, __u32 data)
{
    return add_attribute_Specific(nlms, maxlen, type, &data, sizeof(__u32));
}

int add_attribute_Specific(struct nlmsghdr *nlms, int maxlen, int type, const void *data,
          int alen)
{
    int len = RTA_LENGTH(alen);
    struct rtattr *rta;

    if (NLMSG_ALIGN(nlms->nlmsg_len) + RTA_ALIGN(len) > maxlen) {
        fprintf(stderr, "add_attribute_Specific ERROR: message exceeded bound of %d\n",maxlen);
        return -1;
    }
    rta = TAIL_OF_NLMS(nlms);
    rta->rta_type = type;
    rta->rta_len = len;
    memcpy(RTA_DATA(rta), data, alen);
    nlms->nlmsg_len = NLMSG_ALIGN(nlms->nlmsg_len) + RTA_ALIGN(len);
    return 0;
}

int bind_netlink_total(struct netlink_manager *netl, unsigned subscriptions)
{
    return bind_netlink_by_protocol(netl, subscriptions, NETLINK_ROUTE);
}

//bind netlink socket by protocol
int bind_netlink_by_protocol (struct netlink_manager *netl, unsigned subscriptions,
              int protocol)
{
    socklen_t addr_len;
    int buf = 32768;

    memset(netl, 0, sizeof(*netl));

    netl->protocol = protocol;
    netl->fd = socket(AF_NETLINK, SOCK_RAW | SOCK_CLOEXEC, protocol);
    if (netl->fd < 0) {
        perror("Cannot open netlink socket");
        return -1;
    }

    if (setsockopt(netl->fd,SOL_SOCKET,SO_SNDBUF,&buf,sizeof(buf)) < 0) {
        perror("SO_SNDBUF");
        return -1;
    }

    if (setsockopt(netl->fd,SOL_SOCKET,SO_RCVBUF,&buf,sizeof(buf)) < 0) {
        perror("SO_RCVBUF");
        return -1;
    }

    memset(&netl->local, 0, sizeof(netl->local));
    netl->local.nl_family = AF_NETLINK;
    netl->local.nl_groups = subscriptions;

    if (bind(netl->fd, (struct sockaddr*)&netl->local, sizeof(netl->local)) < 0) {
        perror("bind netlink socket failed");
        return -1;
    }
    addr_len = sizeof(netl->local);
    if (getsockname(netl->fd, (struct sockaddr*)&netl->local, &addr_len) < 0) {
        perror("getsockname failed");
        return -1;
    }
    if (addr_len != sizeof(netl->local)) {
        fprintf(stderr, "error:address length %d\n", addr_len);
        return -1;
    }
    if (netl->local.nl_family != AF_NETLINK) {
        fprintf(stderr, "error:address family %d\n", netl->local.nl_family);
        return -1;
    }
    netl->seq = time(NULL);
    return 0;
}

//dump data
int extra_dump_filter(struct netlink_manager *netl, int family, int type,
                __u32 filt_mask)
{
    struct {
        struct nlmsghdr nlms;
        struct ifinfomsg ifi;
        /* attribute has to be NLMSG aligned */
        struct rtattr rta1 __attribute__ ((aligned(NLMSG_ALIGNTO)));
        __u32 filter_mask;
    } req;

    memset(&req, 0, sizeof(req));
    req.nlms.nlmsg_len = sizeof(req);
    req.nlms.nlmsg_type = type;
    req.nlms.nlmsg_flags = NLM_F_DUMP|NLM_F_REQUEST;
    req.nlms.nlmsg_pid = 0;
    req.nlms.nlmsg_seq = netl->dump = ++netl->seq;
    req.ifi.ifi_family = family;

    req.rta1.rta_type = IFLA_EXT_MASK;
    req.rta1.rta_len = RTA_LENGTH(sizeof(__u32));
    req.filter_mask = filt_mask;

    return send(netl->fd, (void*)&req, sizeof(req), 0);
}

int extra_request_dump(struct netlink_manager *netl, int family, int type)
{
    return extra_dump_filter(netl, family, type, RTEXT_FILTER_VF);
}

//dump file filter
int dump_file_filter(struct netlink_manager *netl,
               const struct dump_filter_message *filter_mes)
{
    struct sockaddr_nl nlmes;
    struct iovec iov;
    struct msghdr msg = {
        .msg_name = &nlmes,
        .msg_namelen = sizeof(nlmes),
        .msg_iov = &iov,
        .msg_iovlen = 1,
    };
    char buf[16384];
    int dump_intr = 0;

    iov.iov_base = buf;
    while (1) {
        int status;
        const struct dump_filter_message *a;
        int found_done = 0;
        int msglen = 0;

        iov.iov_len = sizeof(buf);
        status = recvmsg(netl->fd, &msg, 0);

        if (status < 0) {
            if (errno == EINTR || errno == EAGAIN)
                continue;
            fprintf(stderr, "netlink receive error %s (%d)\n",
                strerror(errno), errno);
            return -1;
        }

        if (status == 0) {
            fprintf(stderr, "EOF on netlink\n");
            return -1;
        }

        if (netl->dump_file)
            fwrite(buf, 1, NLMSG_ALIGN(status), netl->dump_file);

        for (a = filter_mes; a->filter; a++) {
            struct nlmsghdr *nlms1 = (struct nlmsghdr*)buf;
            msglen = status;

            while (NLMSG_OK(nlms1, msglen)) {
                int err = 0;

                nlms1->nlmsg_flags &= ~a->flag;

                if (nlmes.nl_pid != 0 ||
                    nlms1->nlmsg_pid != netl->local.nl_pid ||
                    nlms1->nlmsg_seq != netl->dump)
                    goto skip_it;

                if (nlms1->nlmsg_flags & NLM_F_DUMP_INTR)
                    dump_intr = 1;

                if (nlms1->nlmsg_type == NLMSG_DONE) {
                    found_done = 1;
                    break; /* process next filter */
                }
                if (nlms1->nlmsg_type == NLMSG_ERROR) {
                    struct nlmsgerr *err = (struct nlmsgerr*)NLMSG_DATA(nlms1);
                    if (nlms1->nlmsg_len < NLMSG_LENGTH(sizeof(struct nlmsgerr))) {
                        fprintf(stderr,
                            "ERROR truncated\n");
                    } else {
                        errno = -err->error;
                        if (netl->protocol == NETLINK_SOCK_DIAG &&
                            (errno == ENOENT ||
                             errno == EOPNOTSUPP))
                            return -1;

                        perror("RTNETLINK answers");
                    }
                    return -1;
                }

                if (!netl->dump_file) {
                    err = a->filter(&nlmes, nlms1, a->mes);
                    if (err < 0)
                        return err;
                }

skip_it:
                nlms1 = NLMSG_NEXT(nlms1, msglen);
            }
        }

        if (found_done) {
            if (dump_intr)
                fprintf(stderr,
                    "Dump was interrupted and may be inconsistent.\n");
            return 0;
        }

        if (msg.msg_flags & MSG_TRUNC) {
            fprintf(stderr, "Message truncated\n");
            continue;
        }
        if (msglen) {
            fprintf(stderr, "remain size %d\n", msglen);
            exit(1);
        }
    }
}

int dump_file_filter_total(struct netlink_manager *netl,
             filter_type filter,
             void *mes, __u16 flag)
{
    const struct dump_filter_message fil1[2] = {
        { .filter = filter, .mes = mes, .flag = flag, },
        { .filter = NULL,   .mes = NULL, .flag = 0, },
    };

    return dump_file_filter(netl, fil1);
}

//get index by cache
static struct cache *get_index(unsigned index)
{
    struct pointer *node;
    unsigned ind = index & (MAXSIZE - 1);

    FOR_EACH(node, &s_index_head[ind]) {
        struct cache *cac
            = VESSEL_OF(node, struct cache, index_hash);
        if (cac->index == index)
            return cac;
    }

    return NULL;
}

//init dump
void init_map(struct netlink_manager *rtnl)
{
    int isinited = 0;

    if (isinited)
        return;

    if (extra_request_dump(rtnl, AF_UNSPEC, RTM_GETLINK) < 0) {
        perror("dump request failed");
        exit(1);
    }

    if (RTNL_DUMP_FILTER(rtnl, get_index, NULL) < 0) {
        fprintf(stderr, "dump stop\n");
        exit(1);
    }

    isinited = 1;
}

//get name by cache
static struct cache *get_name(const char *name)
{
    struct pointer *node;
    unsigned ind = name_hash(name) & (MAXSIZE - 1);

    FOR_EACH(node, &s_name_head[ind]) {
        struct cache *cac
            = VESSEL_OF(node, struct cache, name_hash);

        if (strncmp(cac->name, name, IFNAMSIZ) == 0)
            return cac;
    }

    return NULL;
}

//get name hash
unsigned name_hash(const char *name)
{
    unsigned number = 5381;

    while (*name)
        number = ((number << 5) + number) + *name++; /* hash * 33 + c */

    return number;
}

//get index from name
unsigned from_name_get_index(const char *name)
{
    const struct cache *cac;
    unsigned ind;

    if (name == NULL)
        return 0;

    cac = get_name(name);
    if (cac)
        return cac->index;

    ind = if_nametoindex(name);
    if (ind == 0)
        sscanf(name, "if%u", &ind);
    return ind;
}

//close netlink
void close_netlink(struct netlink_manager *netl)
{
    if (netl->fd >= 0) {
        close(netl->fd);
        netl->fd = -1;
    }
}

//send message to rtnetlink
int talk_to_rtnetlink(struct netlink_manager *netl, struct nlmsghdr *nlms,
          struct nlmsghdr *answer, size_t maxlen)
{
    struct iovec message_iovec = {
        .iov_base = (void*) nlms,
        .iov_len = nlms->nlmsg_len
    };

    int result;
    char   buffer[32768];
    unsigned sequence;
    struct nlmsghdr *nlmessage1;
    struct sockaddr_nl nladdress;

    struct msghdr message = {
        .msg_name = &nladdress,
        .msg_namelen = sizeof(nladdress),
        .msg_iov = &message_iovec,
        .msg_iovlen = 1,
    };

    memset(&nladdress, 0, sizeof(nladdress));

    nlms->nlmsg_seq = sequence = ++netl->seq;

    nladdress.nl_family = AF_NETLINK;

    if (answer == NULL) {
        nlms->nlmsg_flags |= NLM_F_ACK;
    }

    result = sendmsg(netl->fd, &message, 0);
    if (result < 0) {
        perror("talk_to_rtnetlink return failed");
        return -1;
    }

    memset(buffer,0,sizeof(buffer));

    message_iovec.iov_base = buffer;
    while (1) {
        message_iovec.iov_len = sizeof(buffer);
        result = recvmsg(netl->fd, &message, 0);

        if (result == 0) {
            fprintf(stderr, "netlink EOF error\n");
            return -1;
        } else if (result < 0) {
            if (errno == EAGAIN || errno == EINTR)
                continue;
            fprintf(stderr, "netlink receive error %s (%d)\n",
                strerror(errno), errno);
            return -1;
        }

        if (message.msg_namelen != sizeof(nladdress)) {
            fprintf(stderr, "msg_namelen == %d\n", message.msg_namelen);
            exit(1);
        }
        for (nlmessage1 = (struct nlmsghdr*)buffer; result >= sizeof(*nlmessage1); ) {
            int len = nlmessage1->nlmsg_len;
            int l = len - sizeof(*nlmessage1);

            if (len > result || l < 0) {
                if (message.msg_flags & MSG_TRUNC) {
                    fprintf(stderr, "message Truncated\n");
                    return -1;
                }
                fprintf(stderr, "error message length is %d\n", len);
                exit(1);
            }

            if (nladdress.nl_pid != 0 ||
                nlmessage1->nlmsg_pid != netl->local.nl_pid ||
                nlmessage1->nlmsg_seq != sequence) {
                /* Skip that message adn don't forget. */
                nlmessage1 = (struct nlmsghdr*)((char*)nlmessage1 + NLMSG_ALIGN(len));
                result -= NLMSG_ALIGN(len);
                continue;
            }

            if (nlmessage1->nlmsg_type == NLMSG_ERROR) {
                struct nlmsgerr *err = (struct nlmsgerr*)NLMSG_DATA(nlmessage1);
                if (l < sizeof(struct nlmsgerr)) {
                    fprintf(stderr, "truncated orrur ERROR\n");
                } else if (!err->error) {
                    if (answer) {
                        memcpy(answer, nlmessage1,
                               MIN(maxlen, nlmessage1->nlmsg_len));
                    }
                    return 0;
                }

                if (netl->protocol != NETLINK_SOCK_DIAG) {
                    fprintf(stderr, "error(rtnetlink): %s\n", strerror(-err->error));
                }
                errno = -err->error;
                return -1;
            }

            if (answer) {
                memcpy(answer, nlmessage1, MIN(maxlen, nlmessage1->nlmsg_len));
                return 0;
            }

            nlmessage1 = (struct nlmsghdr*)((char*)nlmessage1 + NLMSG_ALIGN(len));
            result -= NLMSG_ALIGN(len);
            fprintf(stderr, "answer error occur\n");
        }

        if (message.msg_flags & MSG_TRUNC) {
            fprintf(stderr, "truncated message\n");
            continue;
        }

        if (result) {
            fprintf(stderr, "remain of size %d\n", result);
            exit(1);
        }
    }
}
