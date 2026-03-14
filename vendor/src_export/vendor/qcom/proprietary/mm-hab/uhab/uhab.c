//******************************************************************************************************************************
// Copyright (c) 2016-2019 Qualcomm Technologies, Inc.
// All Rights Reserved.
// Confidential and Proprietary - Qualcomm Technologies, Inc.
//******************************************************************************************************************************

/**
********************************************************************************************************************************
* @file  uhab.c
* @brief Implements HAB client library
********************************************************************************************************************************
*/
#include <errno.h>
#include <fcntl.h>
#ifndef WIN32
#include <unistd.h>
#include <sys/ioctl.h>
#include <sys/mman.h>
#else
#include <io.h>
#include <assert.h>
#endif
#include <stdio.h>
#include <string.h>
#include <stdint.h>
#include <stdlib.h>
#include <sys/types.h>
#include <pthread.h>
#include <stdarg.h>

#ifdef __QNXNTO__
#include <sys/iofunc.h>
#include <sys/dispatch.h>
#include <dll_utils_i.h>
#endif

#include "habmm.h"
#if defined(__ANDROID__)
#include <linux/hab_ioctl.h>
#include <android/log.h>
#elif defined(__linux__)
#include "linux/hab_ioctl.h"
#ifdef HAB_DESKTOP_USER
#include <bsd/string.h>
#elif defined(USE_GLIB)
#include <glib.h>
#define strlcpy g_strlcpy
#endif
#else
#include "hab_ioctl.h"
#ifdef __INTEGRITY
#include "pmem.h"
#include "pmemext.h"
#elif defined(WIN32)
#include <zmq.h>
#else
//desktop
#endif
#endif

#ifdef __linux__
#include <sys/syscall.h>
#define gettid() syscall(SYS_gettid)
#define HAB_DEVNODE "/dev/hab"
#endif

#ifdef __INTEGRITY
#define gettid() ((unsigned int)(uintptr_t)pthread_self())
#endif

#ifdef WIN32
extern size_t strlcpy(char *dst, char const *src, size_t s);
#define gettid() pthread_getw32threadid_np(pthread_self ())
#endif

/* Macros */
char uhab_ver_rev[]="$Date: 2020/04/07 $ $Change: 23301301 $ $Revision: #76 $";

#ifndef PAGE_SIZE
#define PAGE_SIZE 4096   // if this has not been defined so far
#endif

static int g_log_level = 0;

#ifdef __QNXNTO__
#include "logger_utils.h"
#define UHAB_LOG(_fmt_, ...) \
    do { \
        logger_log(QCLOG_AMSS_MM, 0, _SLOG_INFO, "%s: " _fmt_, __func__, ##__VA_ARGS__); \
    } while(0)
#define UHAB_DBG(_fmt_, ...) \
    do { \
        if (g_log_level > 0) logger_log(QCLOG_AMSS_MM, 0, _SLOG_INFO, "%s: " _fmt_, __func__, ##__VA_ARGS__); \
    } while(0)
#elif defined (ANDROID)
#define UHAB_LOG(_fmt_, ...) \
    do { \
        __android_log_print(ANDROID_LOG_INFO, "uhab", "%s: " _fmt_, __func__, ##__VA_ARGS__); \
    } while(0)
#ifdef _DEBUG
#define UHAB_DBG(_fmt_, ...) \
    do { \
        __android_log_print(ANDROID_LOG_DEBUG, "uhab", "%s: " _fmt_, __func__, ##__VA_ARGS__); \
    } while(0)
#else
#define UHAB_DBG(_fmt_, ...)
#endif
#elif defined (__INTEGRITY)
#define UHAB_LOG(_fmt_, ...) \
    do { \
        fprintf(stderr, "uhab:info(%X:%X):%s: " _fmt_ "\n", getpid(), gettid(), __func__, ##__VA_ARGS__); \
    } while(0)
#define UHAB_DBG(_fmt_, ...) \
    do { \
        if (g_log_level > 0) fprintf(stderr, "uhab:debug(%X:%X):%s: " _fmt_ "\n", getpid(), gettid(), __func__, ##__VA_ARGS__); \
    } while(0)
#else
#define UHAB_LOG(_fmt_, ...) \
    do { \
        fprintf(stderr, "uhab:info(%d:%lu):%s: " _fmt_ "\n", getpid(), gettid(), __func__, ##__VA_ARGS__); \
    } while(0)
#define UHAB_DBG(_fmt_, ...) \
    do { \
        if (g_log_level > 0) fprintf(stderr, "uhab:debug(%d:%lu):%s: " _fmt_ "\n", getpid(), gettid(), __func__, ##__VA_ARGS__); \
    } while(0)
#endif

#if defined (__linux__) || defined (__QNXNTO__) || defined(WIN32)
static void initialize_logging()
{
	char *str_dbg;

	str_dbg = getenv("HAB_DEBUG");
	if (str_dbg)
	{
		g_log_level = atoi(str_dbg);
	}
}
#endif

//#define DO_UHAB_TRACE

#ifdef DO_UHAB_TRACE
#define UHAB_TRACE_IN(__vcid__) UHAB_LOG(">> vc %X", __vcid__)
#define UHAB_TRACE_OUT(__vcid__) UHAB_LOG("<< vc %X", __vcid__)
#else
#define UHAB_TRACE_IN(__vcid__)
#define UHAB_TRACE_OUT(__vcid__)
#endif

/* Global variables */
#ifndef WIN32
static int fd = -1;
#else
void *fd = NULL; // this is the p2p context for win32 case
#endif

#ifdef __INTEGRITY
Connection connection;
#endif
static int refcnt = 0;

typedef enum _imp_mmap_node_t {
	HAB_IMP_MMAP_NODE_FD = 0,
	HAB_IMP_MMAP_NODE_UVA,
} imp_mmap_node_t;

struct imp_mmap_node {
	imp_mmap_node_t type;
	uint32_t exportid;
	int64_t value;
	uint32_t size;
	struct imp_mmap_node *next;
};

static pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;
#if !defined(__QNXNTO__) && !defined(__INTEGRITY)
static struct imp_mmap_node *gimp_mmap_list = NULL;
static int impmmap_total = 0;
#endif

#ifdef __QNXNTO__
#define HAB_DEVNODE "/dev/hab/hab"

#define FIELD_SIZE(__struct__, __member__) sizeof(((__struct__*)0)->__member__)

int hab_DevCtl(_Uint16t type,
    const void *snd, int snd_size,
    const void *snd2, int snd2_size,
    void *rcv, int rcv_size,
    void *rcv2, int rcv2_size) {
    struct _io_msg    hdr;
    int                status = -1;
    iov_t            siov[3] = { {&hdr, sizeof(hdr)}, {(void*)snd, snd_size}, {(void*)snd2, snd2_size}};
    iov_t            riov[2] = { {rcv, rcv_size}, {rcv2, rcv2_size}}; // this is only formated for hab_recv to have size first, then actual msg. for hab_open, only one rcv buffer is provided
    int                sparts = 1, rparts = 0;

	/* Send: Part 1 */
	hdr.type = _IO_MSG;
	hdr.combine_len = sizeof(hdr);
	hdr.mgrid = _IOMGR_QC_HAB;
	hdr.subtype = type;

	if (snd != NULL)
		sparts++;
	if (snd2 != NULL)
		sparts++;

	// for variable size of the receive it has to depend on the reply header, which is not used here
	// predefined protocol is used instead. fixed size reply first, variable size reply at the end
	if (rcv != NULL)
		rparts = 1; // simple one part reply, no copy is needed. reply filled to sender buffer directly
	if (rcv2 != NULL) {
	  	//assert(rcv); // first recv buffer has to be provided
		if (rcv2_size == FIELD_SIZE(struct hab_recv, sizebytes)) {
			rparts = 2; // recv's reply size is returned through rpart, the data is directly copied in driver
			SETIOV(&riov[0], rcv2, rcv2_size);
			SETIOV(&riov[1], rcv, rcv_size);
		} else if (rcv_size == FIELD_SIZE(struct hab_info, ids)) {
			rparts = 2; // rcv2 actual filled length is not returned
			// rpart order is normal
		}
	}

	status = MsgSendv_r(fd, siov, sparts, riov, rparts); /* return exact status */

	if (status != 0 && status != -ETIMEDOUT && status != -EAGAIN) {
		UHAB_LOG("MsgSendv failed to send message (device_id:0x%p, type:0x%x), return %d\n", snd, type, status);
	}

    return status;
}
#endif
#ifdef __INTEGRITY
#define BUF_IDX_RECV 4
#define BUF_IDX_RECV_SZ_REQ 5
#define BUF_IDX_MAX 7

// this version handles up to 2 return values from driver
int hab_DevCtl(int type,
	const void *snd, int snd_size,
	const void *snd2, int snd2_size,
	void *rcv, int rcv_size,
	void *rcv2, int rcv2_size)
{
	Error e = Success;
	int32_t ret = 0;
	Buffer B[BUF_IDX_MAX] = {0}; // please make sure this struct matches the driver side
	int buf_idx  = 0;
	unsigned int pid = (unsigned int)getpid();

	B[buf_idx].BufferType =  DataImmediate;
	B[buf_idx].TheAddress = type;
	B[buf_idx].Transferred = 0;
	buf_idx++;

	B[buf_idx].BufferType =  DataImmediate;
	B[buf_idx].TheAddress = (Address)pid;
	B[buf_idx].Length = sizeof(pid);
	B[buf_idx].Transferred = 0;
	buf_idx++;

	B[buf_idx].BufferType =  DataBuffer;
	B[buf_idx].TheAddress = (Address)snd;
	B[buf_idx].Length = snd_size;
	B[buf_idx].Transferred = 0;
	buf_idx++;

	B[buf_idx].BufferType =  DataBuffer | WaitForReply;
	B[buf_idx].TheAddress = (Address)snd2;
	B[buf_idx].Length = snd2_size;
	B[buf_idx].Transferred = 0;
	buf_idx++;

	B[buf_idx].BufferType =  DataBuffer;
	B[buf_idx].TheAddress = (Address)rcv;
	B[buf_idx].Length = rcv_size;
	B[buf_idx].Transferred = 0;
	buf_idx++;

	B[buf_idx].BufferType =  DataImmediate;
	B[buf_idx].Transferred = 0; // recv() required size if incoming buffer is too small
	buf_idx++;

	B[buf_idx].BufferType =  DataImmediate | LastBuffer;
	B[buf_idx].Transferred = 0; // return value

	e = SynchronousSend(connection,B);
	ret = (int)B[buf_idx].TheAddress; // return value is from driver directly
	if (e != Success) {
		UHAB_LOG("failed to send 0x%x of snd1 %d, snd2 %d, ret %d, recv %d, recv2 %d\n",
			type, snd_size, snd2_size, e, ret, rcv_size, rcv2_size);
		// ToDo: do we need to convert INTEGRITY-include/INTEGRITY_enum_error.h to posix errno?
		ret = -EPERM;
	} else if (ret && ret != -ETIMEDOUT) {
	  //UHAB_LOG("hab driver return error! ret %d, ret length %d, ret transfered %d\n",
	  //	ret, B[BUF_IDX_RECV].Length, B[BUF_IDX_RECV].Transferred);
	}

	if (rcv2 != NULL) { // for hab_recv and hab_query only with vmid
		// recv size will not be provided if there is error already
		uint32_t *recv_size = (uint32_t *)rcv2; // rcv2 is msg retrieved size, but names for query
		if (ret)
			*recv_size = (int)B[BUF_IDX_RECV_SZ_REQ].TheAddress; //if failed, provide caller the size required! how about query failure?
		else
			*recv_size = (uint32_t)B[BUF_IDX_RECV].Transferred; //if succeeded, take the rcv size of msg received in recv_buffer. how about query?
	}

	if (buf_idx >= BUF_IDX_MAX)
		UHAB_LOG("connection buffer index %d overflow %d\n", buf_idx, BUF_IDX_MAX);
	return ret;
}
#endif
#ifdef __linux__
// linux version handle return value within the ioctl parameter, the rest is ignored
int hab_DevCtl(int type,
	const void *snd, int snd_size,
	const void *snd2, int snd2_size,
	void *rcv, int rcv_size,
	void *rcv2, int rcv2_size)
{
	int ret = ioctl(fd, type, snd);
	if (ret == -1) {
		ret = -errno;
	} else if (ret != 0) {
		UHAB_LOG("unexpected error code %d returned\n", ret);
	}

	return ret;
}
#endif
#ifdef WIN32
extern int create_fd(void **fd);
extern int destroy_fd(void *fd);
extern 	int hab_DevCtl(int type,
	const void *snd, int snd_size,
	const void *snd2, int snd2_size,
	void *rcv, int rcv_size,
	void *rcv2, int rcv2_size);
#endif


#if !defined(__QNXNTO__) && !defined(__INTEGRITY)
//==================== utility functions ====================
static struct imp_mmap_node *create_imp_mmap_node (uint32_t export_id,
			imp_mmap_node_t type, int64_t value, uint32_t size_bytes) {
	struct imp_mmap_node *node = NULL;

	node = (struct imp_mmap_node *)malloc(sizeof(struct imp_mmap_node));
	if (!node) {
		UHAB_LOG("failed to malloc imp_mmap_node\n");
		return NULL;
	}

	node->type = type;
	node->exportid = export_id;
	node->value = value;
	node->size = size_bytes;

	return node;
}

void list_add(struct imp_mmap_node * node, struct imp_mmap_node ** head) {
	// add to the head
	struct imp_mmap_node *tmp = NULL;
    pthread_mutex_lock(&mutex);
	if (!(*head)) {
		*head = node;
		node->next = NULL;
	} else {
		tmp = *head;
		*head = node;
		node->next = tmp;
	}
	impmmap_total++;
    pthread_mutex_unlock(&mutex);
}

// return node has the same user address, or NULL returned if not found
// input is export id and uva
static struct imp_mmap_node * list_detach(imp_mmap_node_t type,
		int64_t value, uint32_t exp_id, struct imp_mmap_node ** head) {
	struct imp_mmap_node *tmp = NULL, *prev = NULL;

    pthread_mutex_lock(&mutex);
	if (!(*head)) {
		UHAB_LOG("wrong list head NULL\n");
        pthread_mutex_unlock(&mutex);
		return NULL;
	}

	tmp = *head;
	if (tmp->value == value && tmp->type == type && tmp->exportid == exp_id) { // head is the one
		*head = tmp->next;
		impmmap_total--;
        pthread_mutex_unlock(&mutex);
		return tmp;
	}
	prev = tmp;
	while (tmp) {
		if (tmp->value == value && tmp->type == type && tmp->exportid == exp_id) {
            prev->next = tmp->next; // detach the current one
			impmmap_total--;
            UHAB_DBG("find matching type %d uva 0x%llx expid %d to detach\n", type, (long long)value, exp_id);
            break;
		}
		prev = tmp;
		tmp = tmp->next; // traves to the tail (NULL)
	}
	pthread_mutex_unlock(&mutex);
    return tmp;
}
#endif
//=================== UHAB functions =======================
/* habmm_socket_open
Params:
handle - An opaque handle associated with a successful virtual channel creation
MM_ID - multimedia ID used to allocate the physical channels to service all
the virtual channels created through this open
timeout - timeout value specified by the client to avoid forever block
flags - future extension

Return:
status (success/failure/timeout)
*/

int32_t habmm_socket_open(int32_t *handle, uint32_t mm_ip_id,
		uint32_t timeout, uint32_t flags)
{
	int32_t ret = 0;

	struct hab_open arg = {
		.vcid = 0, // out
		.mmid = mm_ip_id,
		.timeout = timeout,
		.flags = flags,
	};

	if (!handle) {
		UHAB_LOG("Error! handle pointer is NULL!\n");
		return -EINVAL;
	}

	UHAB_TRACE_IN(*handle);

	pthread_mutex_lock(&mutex);
	if (0 == refcnt) { // first time
#if defined (__linux__) || defined (__QNXNTO__)
		initialize_logging();
#endif
#ifdef __QNXNTO__
		UHAB_DBG("hab: refcnt %d wait for hab device node..\n", refcnt);
		Resource_BlockWait(HAB_DEVNODE);
#endif
#ifdef __INTEGRITY
#ifdef HAB_FE
		while (RequestResource((Object*)&connection, "habSndConnection_fe", NULL)
			!= Success)
			usleep(10000);
#else
		while (RequestResource((Object*)&connection, "habSndConnection", NULL)
			!= Success)
			usleep(10000);
#endif
		fd = 0; // this is not used in GHS
		refcnt++;
#elif defined(WIN32)
		create_fd(&fd);
		assert(fd);
#else
		fd = open(HAB_DEVNODE, O_RDWR);  // ToDo: single node only
		if (-1 != fd) {
			UHAB_DBG("hab: opened fd %d\n", fd);
			refcnt++;
		} else {
			UHAB_LOG("hab: open failed, error code %d %s\n", errno, strerror(errno));
			ret = -errno;
		}
#endif
	} else {
		refcnt++;
		UHAB_DBG("hab: re-using fd %d, cnt %d, mmid %d, timeout %d\n", fd, refcnt, mm_ip_id, timeout);
	}
	pthread_mutex_unlock(&mutex);

	if (-1 != fd) {
		ret = hab_DevCtl(IOCTL_HAB_VC_OPEN, &arg, sizeof(arg), NULL, 0, &arg.vcid, sizeof(arg.vcid), NULL, 0);
		if (ret) {
			if (ret != -ETIMEDOUT)
				UHAB_LOG("fd %d, refcnt %d, return %d, vcid %x\n", fd, refcnt, ret, arg.vcid);

			pthread_mutex_lock(&mutex);
			refcnt--;
			if (!refcnt) {
#ifdef WIN32
				// failed to create fd/context, no further activity in this by marking fd to -1
				UHAB_LOG("no further communication to hab driver if the very first hab socket open failed\n");
#elif !defined(__INTEGRITY)
				UHAB_DBG("fd %d, refcnt %d, return %d, vcid %x, close fd now...\n", fd, refcnt, ret, arg.vcid);
				close(fd);
#endif
				fd = -1;
			} else if (refcnt < 0)
				UHAB_LOG("fd %d, refcnt %d, return %d, vcid %x, refcnt becomes negative\n",
						fd, refcnt, ret, arg.vcid);

			pthread_mutex_unlock(&mutex);
		} else {
			UHAB_LOG("opened fd %d, refcnt %d, return %d, vcid %x\n", fd, refcnt, ret, arg.vcid);
		}
	}

	*handle = (ret == 0) ? arg.vcid : 0;

	UHAB_TRACE_OUT(*handle);

	return ret;
}

/* habmm_socket_close
Params:

handle - handle to the virtual channel that was created by habmm_socket_open
       - special case
         When the handle is actually MMID rather than the vchan's handle, it
         means to cancel any further open over this MMID in this process.
Return:
status - (success/failure)
*/

int32_t habmm_socket_close(int32_t handle)
{
	int32_t ret = 0;
	int32_t is_vchan = 0;

	struct hab_close arg = {
		.vcid = handle,
		.flags = 0,
	};

	UHAB_TRACE_IN(handle);

	/* no input value check here, and relying on the ret value */
	ret = hab_DevCtl(IOCTL_HAB_VC_CLOSE, &arg, sizeof(arg), NULL, 0, NULL, 0, NULL, 0);

	/*
	 * sort of tricky/hard-coding, and tightly based on the fact,
	 *  - vchan's handle[31:20] is the major of MMID, and major is > 100.
	 *  - MMID[23:0] with major as MMID[15:0] and minior as MMID[23:16] is
	 *    passed in the open-cancel case.
	 * So need relevant change when the vchan handle and MMID layout change.
	 */
	is_vchan = (handle>>24);

	/*
	 * do not touch refcnt or fd in such below cases,
	 *  - when it is MMID open-cancel case
	 *  - failed to close a vchan due to some reasons(e.g., invalid handle)
	 */
	if (ret || !is_vchan) {
		UHAB_LOG("fd %d, refcnt %d, handle 0x%x, is_vchan %d, return %d, vcid %x\n",
			fd, refcnt, handle, is_vchan, ret, arg.vcid);
		UHAB_TRACE_OUT(handle);
		return ret;
	}

	pthread_mutex_lock(&mutex);
	refcnt--;
	if (0 == refcnt) {
		UHAB_LOG("close fd %d, refcnt %d, vcid %X\n", fd, refcnt, handle);
#ifdef WIN32
		destroy_fd(fd);
#elif !defined(__INTEGRITY)
		close(fd);
#endif
		fd = -1;
	} else {
		UHAB_LOG("skip close fd %d, refcnt %d, vcid %X\n", fd, refcnt, handle);
	}
	pthread_mutex_unlock(&mutex);

	UHAB_TRACE_OUT(handle);
	return ret;
}

/* habmm_socket_send
Params:

handle - handle created by habmm_socket_open
src_buff - data to be send across the virtual channel
size_bytes - size of the data to be send. Either the whole packet is sent or not
flags - future extension

Return:
status (success/fail/disconnected)
*/

int32_t habmm_socket_send(int32_t handle, void *src_buff,
			uint32_t size_bytes, uint32_t flags)
{
	int32_t ret = 0;
	struct hab_send arg = {
		.vcid = handle,
		.data = (uintptr_t) src_buff,
		.sizebytes = size_bytes,
		.flags = flags,
	};

	UHAB_TRACE_IN(handle);

	if (!src_buff || !size_bytes) {
		UHAB_LOG("Error! Nothing to send, src_buff(%p), size_bytes(%u)! vcid %X\n",
				src_buff, size_bytes, handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	ret = hab_DevCtl(IOCTL_HAB_SEND, &arg, sizeof(arg), src_buff, arg.sizebytes, NULL, 0, NULL, 0);
	if (ret)
		UHAB_LOG("fd %d, return %d, vcid %X\n",fd, ret, handle);

	UHAB_TRACE_OUT(handle);
	return ret;
}


/* habmm_socket_recv
Params:

handle - communication channel created by habmm_socket_open
dst_buff - buffer pointer to store received data
size_bytes - size of the dst_buff. returned value shows the actual
bytes received.
timeout - timeout value specified by the client to avoid forever block
flags - future extension


Return:
status (success/failure/timeout/disconnected)
*/
int32_t habmm_socket_recv(int32_t handle, void *dst_buff, uint32_t *size_bytes,
					uint32_t timeout, uint32_t flags)
{
	int32_t ret = 0;
	struct hab_recv arg = {
		.vcid = handle,
		.data = (uintptr_t) dst_buff,
		.sizebytes = *size_bytes,
		.flags = flags,
	};

	(void)timeout;

	UHAB_TRACE_IN(handle);

	if (!dst_buff || !size_bytes) {
		UHAB_LOG("Error! NULL pointer, dst_buff(%p), size_bytes(%p)! vcid %X\n", dst_buff, size_bytes, handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	if (*size_bytes == 0) {
		UHAB_LOG("Error! attemps to read 0 byte! vcid %X\n", handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	ret = hab_DevCtl(IOCTL_HAB_RECV, &arg, sizeof(arg), NULL, 0, dst_buff, arg.sizebytes, &arg.sizebytes, sizeof(arg.sizebytes));
	if (ret) {
		UHAB_LOG("fd %d, return %d, received bytes %d, vcid %X\n", fd, ret,
             arg.sizebytes, handle);
	}

	*size_bytes = arg.sizebytes; // return actual received bytes

	UHAB_TRACE_OUT(handle);
	return ret;
}

/* habmm_socket_sendto
Params:

handle - handle created by habmm_socket_open
src_buff - data to be send across the virtual channel
size_bytes - size of the data to be send. The packet is fully sent on success,
or not sent at all upon any failure
remote_handle - the destination of this send using remote FE's virtual
channel handle
flags - future extension

Return:
status (success/fail/disconnected)
*/
int32_t habmm_socket_sendto(int32_t handle, void *src_buff, uint32_t size_bytes,
				int32_t remote_handle, uint32_t flags)
{
	UHAB_TRACE_IN(handle);
	(void)handle;
	(void)src_buff;
	(void)size_bytes;
	(void)remote_handle;
	(void)flags;
	UHAB_TRACE_OUT(handle);
	return 0;
}


/* habmm_socket_recvfrom
Params:

handle - communication channel created by habmm_socket_open
dst_buff - buffer pointer to store received data
size_bytes - size of the dst_buff. returned value shows the actual
bytes received.
timeout - timeout value specified by the client to avoid forever block
remote_handle - the FE who sent this message through the connected
virtual channel to BE.
flags - future extension

Return:
status (success/failure/timeout/disconnected)
*/
int32_t habmm_socket_recvfrom(int32_t handle, void *dst_buff,
	uint32_t *size_bytes, uint32_t timeout,
	int32_t *remote_handle, uint32_t flags)
{
	UHAB_TRACE_IN(handle);
	(void)handle;
	(void)dst_buff;
	(void)size_bytes;
	(void)timeout;
	(void)remote_handle;
	(void)flags;
	UHAB_TRACE_OUT(handle);
	return 0;
}

/*
Params:

handle - communication channel created by habmm_socket_open
buff_to_share - buffer to be exported
size_bytes - size of the exporting buffer in bytes
export_id - to be returned by this call upon success
flags - future extension

Return:
status (success/failure)
*/
int32_t habmm_export(int32_t handle, void *buff_to_share, uint32_t size_bytes,
				uint32_t *pexport_id, uint32_t flags)
{
	int32_t ret = 0;
	struct hab_export arg = {
		.vcid = handle,
		.buffer = (uintptr_t) buff_to_share,
		.sizebytes = size_bytes,
		.flags = flags
	};

	UHAB_TRACE_IN(handle);

#ifdef __INTEGRITY
	if (!(flags & HABMM_EXPIMP_FLAGS_FD)) {
		uint64_t port_id = 0;
		ret = pmem_get_portable_id(buff_to_share, &port_id);
		if (ret) {
			UHAB_LOG("pmem_get_portable_id %llx failed. Invalid address 0x%p, vcid %X\n", port_id, buff_to_share, handle);
			return -EINVAL;
		}
		arg.buffer = (uintptr_t) port_id;
	}
#elif WIN32
	arg.buffer = (uintptr_t)((uint8_t*)buff_to_share - (uint8_t*)page_allocator_query_base());
#endif
	if ((!size_bytes) || (size_bytes % PAGE_SIZE)) {
		UHAB_LOG("Error! export size (%d) has to be page aligned and non-zero! vcid %X\n", size_bytes, handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	if (!pexport_id) {
		UHAB_LOG("Error! pexport_id pointer is NULL! vcid %X\n", handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	UHAB_DBG("fd %d, exported bytes %d, memory %p, vcid %X\n", fd, arg.sizebytes, buff_to_share, handle);

	ret = hab_DevCtl(IOCTL_HAB_VC_EXPORT, &arg, sizeof(arg), NULL, 0, &arg.exportid, sizeof(arg.exportid), NULL, 0);
	if (ret)
		UHAB_LOG("return %d, export id %d, vcid %X\n", ret, arg.exportid, handle);
	else {
		*pexport_id = arg.exportid;

		UHAB_DBG("return %d, export id %d, vcid %X\n", ret, arg.exportid, handle);
	}

	UHAB_TRACE_OUT(handle);
	return ret;
}

/*
Params:

handle - communication channel created by habmm_socket_open
buff_shared - buffer to be imported. returned upon success
size_bytes - size of the imported buffer in bytes
import_id - received when exporter sent its exporting ID through
habmm_socket_send() previously
flags - future extension

Return:
status (success/failure)
*/
int32_t habmm_import(int32_t handle, void **buff_shared, uint32_t size_bytes,
				uint32_t export_id, uint32_t flags)
{
	int32_t ret = 0;
	struct hab_import arg = {
		.vcid = handle,
		.sizebytes = size_bytes,
		.exportid = export_id,
		.flags = flags
	};
#if !defined(__QNXNTO__) && !defined(__INTEGRITY)
	struct imp_mmap_node * node;
	imp_mmap_node_t type;
	struct hab_unimport unarg = {
		.vcid = handle,
		.exportid = export_id,
		.flags = flags
	};
	int32_t ret2 = 0;
#endif
	UHAB_TRACE_IN(handle);

	if ((!size_bytes) || (size_bytes % PAGE_SIZE)) {
		UHAB_LOG("Error! import size (%d) has to be page aligned and non-zero! vcid %X\n", size_bytes, handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	if (!buff_shared) {
		UHAB_LOG("Error! buff_shared pointer is NULL! vcid %X\n", handle);
		UHAB_TRACE_OUT(handle);
		return -EINVAL;
	}

	UHAB_DBG("fd %d, exported bytes %d, export id %d, vcid %X\n", fd, arg.sizebytes, arg.exportid, handle);

	ret = hab_DevCtl(IOCTL_HAB_VC_IMPORT, &arg, sizeof(arg), NULL, 0, &arg.index, sizeof(arg.index), NULL, 0);

	if (ret) {
		UHAB_LOG("fd %d, return %d, add map memory %llx, vcid %X\n", fd, ret, (unsigned long long)arg.index, handle);
		UHAB_LOG ("failed to import export id %d\n", export_id);
		UHAB_TRACE_OUT(handle);
		return ret;
	} else
		UHAB_DBG("fd %d, return %d, add map memory %llx, vcid %X\n", fd, ret, (unsigned long long)arg.index, handle);

#ifdef __QNXNTO__
	// Memory is already mapped to this process by the HAB process
	*buff_shared = (void*) arg.index;
#elif  __INTEGRITY
	if (flags & HABMM_EXPIMP_FLAGS_FD) {
		*buff_shared = (void*) arg.index;
		ret = 0;
	} else {
		uint64_t port_id = arg.index;
		ret = pmem_map_from_id(/*PMEM_GRAPHICS_COMMAND_ID*/PMEM_MDP_ID, port_id, buff_shared);//mmid matters if this is loopback testing
	}
	if (ret){
		UHAB_LOG("pmem_map_from_id failed, address = 0x%llx, vcid %X\n", arg.index, handle);
		ret = -EINVAL;
	}
#elif WIN32
	*buff_shared = (void *)(arg.index + (uint8_t*)page_allocator_query_base());
#else
	if (flags & HABMM_EXPIMP_FLAGS_FD) {
		*buff_shared = *(void**)&arg.kva; // Linux variants
		type = HAB_IMP_MMAP_NODE_FD;
		ret = 0;
	} else {
		void *pvoid = NULL;

		type = HAB_IMP_MMAP_NODE_UVA;
		if (flags & HABMM_IMP_FLAGS_FIXED) {
			pvoid =  mmap(*buff_shared, size_bytes, PROT_READ|PROT_WRITE, MAP_SHARED, fd, arg.index);
		} else {
			pvoid =  mmap(0, size_bytes, PROT_READ|PROT_WRITE, MAP_SHARED, fd, arg.index);
		}

		if (MAP_FAILED == pvoid && EFAULT == errno) {
			int grant_fd = (int)arg.kva;

			UHAB_DBG("failed to do hab dev mmap error code %s(%d), try mmap from grant fd\n", strerror(errno), errno);
			if (grant_fd >= 0) {
				if (flags & HABMM_IMP_FLAGS_FIXED) {
					pvoid = mmap(*buff_shared, size_bytes, PROT_READ|PROT_WRITE, MAP_SHARED, grant_fd, arg.index);
				} else {
					pvoid = mmap(0, size_bytes, PROT_READ|PROT_WRITE, MAP_SHARED, grant_fd, arg.index);
				}
				close (grant_fd);
			} else {
				UHAB_LOG("grand fd(%d) is invalid\n", grant_fd);
			}
		}

		if (MAP_FAILED == pvoid) { // -1
			UHAB_LOG("failed to mmap %d bytes at index %llx on fd %d vcid %X uva %p flags %X error code %s(%d)\n",
					 size_bytes, (unsigned long long)arg.index, fd, handle, *buff_shared, flags, strerror(errno), errno);
			ret = -ENOMEM;
			*buff_shared = NULL;
			ret2 = hab_DevCtl(IOCTL_HAB_VC_UNIMPORT, &unarg, sizeof(unarg), NULL, 0, NULL, 0, NULL, 0);
			if (ret2) {
				UHAB_LOG("failed to unimport vcid %X expid %d size %d flags %X return %d\n",
						handle, export_id, flags, size_bytes, ret2);
			}

			UHAB_TRACE_OUT(handle);
			return ret;
		}

		*buff_shared = pvoid;
	}

	node = create_imp_mmap_node(export_id, type, (int64_t)*buff_shared, size_bytes);
	if (!node) {
		UHAB_LOG("failed to create imp_mmap_node\n");
		ret = -ENOMEM;

		if (type == HAB_IMP_MMAP_NODE_FD) {
			close ((int)(intptr_t)*buff_shared);
		} else if (type == HAB_IMP_MMAP_NODE_UVA) {
			int ret_temp = munmap((void*) *buff_shared, size_bytes);

			if (ret_temp) {
				UHAB_LOG("failed to munmap, return %d, error code %s(%d)\n", ret_temp, strerror(errno), errno);
			}
		}

		ret2 = hab_DevCtl(IOCTL_HAB_VC_UNIMPORT, &unarg, sizeof(unarg), NULL, 0, NULL, 0, NULL, 0);
		if (ret2) {
			UHAB_LOG("failed to unimport vcid %X expid %d size %d flags %X return %d\n",
					handle, export_id, flags, size_bytes, ret2);
		}

		UHAB_TRACE_OUT(handle);
		return ret;
	}

	list_add(node, &gimp_mmap_list);
#endif

	UHAB_TRACE_OUT(handle);
	return ret;
}

/*
Params:

in handle - communication channel created by habmm_socket_open
in export_id - all resource allocated with export_id are to be freed
in flags - future extension

Return:
status (success/failure)
*/
int32_t habmm_unexport(int32_t handle, uint32_t export_id, uint32_t flags) {
	int32_t ret = 0;
	struct hab_unexport arg = {
		.vcid = handle,
        .exportid = export_id,
        .flags = flags
	};
	UHAB_TRACE_IN(handle);

	ret = hab_DevCtl(IOCTL_HAB_VC_UNEXPORT, &arg, sizeof(arg), NULL, 0, NULL, 0, NULL, 0);
	if (ret)
		UHAB_LOG("return %d on exportid %d, vcid %X\n", ret, arg.exportid, handle);

	UHAB_TRACE_OUT(handle);
	return ret;
}

/*
Params:

in handle - communication channel created by habmm_socket_open
in export_id - received when exporter sent its exporting ID through
               habmm_socket_send() previously
in buff_shared - received from habmm_import() together with export_id
in flags - future extension

Return:
status (success/failure)
*/
int32_t habmm_unimport(int32_t handle, uint32_t export_id, void *buff_shared, uint32_t flags) {
	int32_t ret = 0;
	struct hab_unimport arg = {
		.vcid = handle,
		.exportid = export_id,
		.flags = flags
	};

#if !defined(__QNXNTO__) && !defined(__INTEGRITY) && !defined(WIN32)
	struct imp_mmap_node *node = NULL;
	imp_mmap_node_t type = 0;

	UHAB_TRACE_IN(handle);

	if (flags & HABMM_EXPIMP_FLAGS_FD) {
		type = HAB_IMP_MMAP_NODE_FD;
	} else {
		type = HAB_IMP_MMAP_NODE_UVA;
	}

	node = list_detach(type, (int64_t)buff_shared, export_id, &gimp_mmap_list);
	if (!node) {
		UHAB_LOG("failed to find node type %d value 0x%llx expid %d\n", type, (long long)node->value, export_id);
		UHAB_TRACE_OUT(handle);
		return ret;
	}

	if (type == HAB_IMP_MMAP_NODE_UVA) {
		ret = munmap(buff_shared, node->size);
		if (ret) {
			UHAB_LOG("return %d on 0x%llx, size %d, exportid %d, vcid %X, error code %s\n",
					ret, (long long)node->value, node->size, node->exportid, handle, strerror(errno));
			UHAB_LOG("failed to unmap address 0x%llx, but continue to unimport in khab!\n", (long long)node->value);
		} else {
			UHAB_DBG("return %d on 0x%llx size %d exportid %d, vcid %X\n",
				ret, (long long)node->value, node->size, node->exportid, handle);
		}
	} else if (type == HAB_IMP_MMAP_NODE_FD) {
		close((int)(intptr_t)buff_shared); // fd
	}

	free(node);
#elif defined(__INTEGRITY)
	UHAB_TRACE_IN(handle);

	if ((flags & HABMM_EXPIMP_FLAGS_FD) == 0) { // do we have to tie uva to exp_id and store to a node?
		ret = pmem_unmap(buff_shared); // pmem v1 assume portable id (pa) is always continuous
		if (ret) {
			UHAB_LOG("failed to pmem_unmap address %p ret %d\n", buff_shared, ret);
			UHAB_TRACE_OUT(handle);
			return ret; // client has to use correct uva do we need to tie uva and exp_id?
		}
	}
#else
	UHAB_TRACE_IN(handle);
	(void)buff_shared;
#endif

	ret = hab_DevCtl(IOCTL_HAB_VC_UNIMPORT, &arg, sizeof(arg), NULL, 0, NULL, 0, NULL, 0);
	if (ret) {
		UHAB_LOG("failed to unimport ret %d, vcid %X\n", ret, handle);
	} else {
	    UHAB_DBG("unimport successful: exportid %d, vcid %X\n", export_id, handle);
    }

	UHAB_TRACE_OUT(handle);
	return ret;
}

/*
 * Description:
 *
 * Query various information of the opened hab socket.
 *
 * Params:
 *
 * in handle - communication channel created by habmm_socket_open
 * in habmm_socket_info - retrieve socket information regarding local and remote
 *                        VMs
 * in flags - future extension
 *
 * Return:
 * status (success/failure)
 *
 */
int32_t habmm_socket_query(int32_t handle, struct hab_socket_info *info,
		uint32_t flags)
{
	int32_t ret = 0;
	char names[sizeof(info->vmname_remote)*2] = {0}; /* single retrieving buffer for two names */

	struct hab_info arg = {
		.vcid = handle,
		.names = (uintptr_t) names,
		.namesize = sizeof(names),
		.flags = flags
	};

	UHAB_TRACE_IN(handle);

	if (!info) {
		ret = -EINVAL;
		UHAB_LOG("return %d on query vcid %X, NULL parameter\n", ret, handle);
		return ret;
	}

	ret = hab_DevCtl(IOCTL_HAB_VC_QUERY, &arg, sizeof(arg), NULL, 0,
					 &arg.ids, sizeof(arg.ids), (void*)(uintptr_t)arg.names, arg.namesize);
	if (ret) {
		UHAB_LOG("return %d on query vcid %X\n", ret, handle);
	} else {
		info->vmid_local = arg.ids & 0xFFFFFFFF;
		info->vmid_remote = (arg.ids & 0xFFFFFFFF00000000UL) >> 32;

#if !defined(__INTEGRITY)
		// ToDo GHS: names needs to be returned properly. now it is conflicting with recv's size
		if (arg.namesize) {
			char *nm = (char*)(uintptr_t)arg.names;
			strlcpy(info->vmname_local, nm, sizeof(info->vmname_local));
			strlcpy(info->vmname_remote, &nm[sizeof(info->vmname_remote)], sizeof(info->vmname_remote)); // single buffer for two names
		} else {
			info->vmname_remote[0] = 0;
			info->vmname_local[0] = 0;
		}
#else
		// ToDo GHS: names needs to be returned properly. now it is conflicting with recv's size
		info->vmname_remote[0] = 0;
		info->vmname_local[0] = 0;
#endif
	}

	UHAB_TRACE_OUT(handle);
	return ret;
}

#if defined(ENABLE_HOST_VM) || defined(__INTEGRITY)
int habmm_vmm_register_event_notification(const char *name, const hab_vmm_client_handler client_func,
									uint32_t vmid_event_mask, uint32_t level,
									void *priv_data, void **handle)
{
	return vmm_register_event_notification(name, client_func, vmid_event_mask, level, priv_data, handle);
}

int habmm_vmm_unregister_event_notification(void *handle)
{
	return vmm_unregister_event_notification(handle);
}
#elif defined(__QNXNTO__)
int habmm_vmm_register_event_notification(const char *name, const hab_vmm_client_handler client_func,
									uint32_t vmid_event_mask, uint32_t level,
									void *priv_data, void **handle)
{
	return ENOSYS;
}

int habmm_vmm_unregister_event_notification(void *handle)
{
	return ENOSYS;
}
#endif
