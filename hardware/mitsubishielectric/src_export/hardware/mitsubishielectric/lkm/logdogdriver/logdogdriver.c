/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 2 and
 * only version 2 as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program; if not, write to the Free Software Foundation, Inc.,
 * 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
#include <linux/init.h>
#include <linux/sched.h>
#include <linux/module.h>
#include <linux/fs.h>
#include <linux/uaccess.h>
#include <linux/poll.h>
#include <linux/slab.h>
#include <linux/rcupdate.h>
#include <linux/sched/signal.h>
#include <linux/string.h>
#include <linux/cdev.h>
#include <asm/siginfo.h>

#include "logdogdriver_internal.h"

MODULE_LICENSE("GPL v2");

#define LOGDOG_NUM_DEVS (1U << MINORBITS)

/**
 * Structure definition of a log management data
 * (for each function type or serial)
 */
struct mld_log {
	char			name[MLD_FILENAME_MAX];	/*!< Name of a function type */
	unsigned char		*buffer;		/*!< Log buffer (ring buffer) */
	size_t			buff_size;		/*!< Size of the log buffer */
	struct device		*dev;		/*!< Device */
	wait_queue_head_t	wq;			/*!< Wait queue for writing */
	struct mutex		mutex;			/*!< Mutex for the log buffer */
	size_t			w_off;			/*!< Write position of the log buffer */
	size_t			r_off;			/*!< Read position of the log buffer */
	int			serialFlag;		/*!< serialFlagType */
	size_t			r_offall;		/*!< Read position of the all log buffer */
	int 			w_alarm_allow;		/*!< Print warning message if buffer owerflow */
};

/** first device number */
static dev_t logdog_major;

/** character device structure */
static struct cdev logdog_cdev;

/** device class */
static struct class *logdog_class;

/** device Config */
static struct device *logdog_dev;

/** device class for funcs */
static struct class *logdog_funcs_class;

/** Process ID of backup request receiver */
static int pid;

/** Number of function types */
static int function_num;

/** List of log definitions for function types */
static struct mld_log_definition *logdef_x;

/** List of log management data for function types */
static struct mld_log *log_x;

/** Flag for driver setting completion */
static bool done_setconfig;

/**
 * Macro for calculating ring buffer offset
 */
#define mld_offset(n)	((n) % log->buff_size)

#define mld_align_floor(n)		((n) / MLD_ALIGN_SIZE * MLD_ALIGN_SIZE)
#define mld_align_ceiling(n)	mld_align_floor(n - 1 + MLD_ALIGN_SIZE)
#define mld_align				mld_align_ceiling
#define mld_size_buf(n)			(*((int32_t *)(log->buffer + (n))))

#define PRT_PREFIX	"logdog driver: "

enum enum_serial_flags {
	SERIAL_FLAG_INIT = 0,
	SERIAL_FLAG_CYCLIC = 0,
	SERIAL_FLAG_SERIAL = 1,
	SERIAL_FLAG_READ_ALL = 2,
	SERIAL_FLAG_READ_AGAIN = 3,
};

#define mld_isSerial()		(log->serialFlag)
#define mld_isReadAll()		(log->serialFlag & SERIAL_FLAG_READ_ALL)
#define mld_isReadAgain()	(log->serialFlag == SERIAL_FLAG_READ_AGAIN)
#define mld_readable_size()	(log->buff_size + (mld_isReadAgain() ? log->r_off : log->w_off) - log->r_offall)

//#define pr_debug pr_info // debug

/**
 * Get filled space size in circular buffer
 * @param[in] log - pointer for log management
 * @return filled space size
 */
static inline size_t mld_buff_count(struct mld_log *log)
{
	if (log->w_off >= log->r_off)
		return log->w_off - log->r_off;
	return log->w_off + log->buff_size - log->r_off;
}

/**
 * Get free space size in circular buffer
 * @param[in] log - pointer for log management
 * @return free space size
 */
static inline size_t mld_buff_space(struct mld_log *log)
{
	if (log->w_off < log->r_off)
	 	return log->r_off - log->w_off - 1;
	return log->r_off + log->buff_size - log->w_off - 1;
}

/**
 * Reading an entry in from the log.
 * @param[in] log - pointer for log management
 * @param[out] buf - read buffer
 * @param[in] count - read size
 * @return Positive count on success, negative error code on failure.
 */
static ssize_t do_read_log_to_user(struct mld_log *log, char __user *buf,
					size_t count)
{
	size_t len;
	size_t msg_start = log->r_off;

	if (mld_isReadAll()) {
		/* reculc size in read all mode if write
		 * log cyclic then total size is changed
		 */
		int32_t nowsize = mld_readable_size();

		msg_start = mld_offset(log->r_offall);
		pr_debug(PRT_PREFIX "%s: isReadAll. msg_start:%zu,count=%zu\n",
						__func__, msg_start, count);

		count = mld_align_floor(count);
		while (count < nowsize) {
			int32_t asize = mld_size_buf(msg_start);

			nowsize -= asize;
			msg_start += asize;
		}
		if (nowsize <= 0) {
			pr_alert(PRT_PREFIX "%s: read size failure count=%zu,msg_start=%zu,nowsize=%d\n",
								__func__, count, msg_start, nowsize);
			/* reset mode */
			log->serialFlag = SERIAL_FLAG_SERIAL;
			return -EFAULT;
		}
		count = nowsize;

		pr_debug(PRT_PREFIX "%s: reculc. msg_start:%zu,count=%zu\n",
						__func__, msg_start, count);
	}

	/*
	 * We read from the msg in two disjoint operations. First, we read from
	 * the current msg head offset up to 'count' bytes or to the end of
	 * the log, whichever comes first.
	 */
	len = min(count, log->buff_size - msg_start);
	if (copy_to_user(buf, log->buffer + msg_start, len)) {
		pr_alert(PRT_PREFIX "%s: copy_to_user failure 1. count=%zu,msg_start=%zu,len=%zu\n",
								__func__, count, msg_start, len);
		/* reset mode */
		if (mld_isReadAll())
			log->serialFlag = SERIAL_FLAG_SERIAL;
		return -EFAULT;
	}

	/*
	 * Second, we read any remaining bytes, starting back at the head of
	 * the log.
	 */
	if (count != len) {
		if (copy_to_user(buf + len, log->buffer, count - len)) {
			pr_alert(PRT_PREFIX "%s: copy_to_user failure 2. count=%zu,msg_start=%zu,len=%zu\n",
									__func__, count, msg_start, len);
			/* reset mode */
			if (mld_isReadAll())
				log->serialFlag = SERIAL_FLAG_SERIAL;
			return -EFAULT;
		}

		pr_debug(PRT_PREFIX "%s: cyclic. len:%zu,count=%zu\n",
						__func__, len, count);
	}

	if (mld_isReadAll()) {
		if (!mld_isReadAgain()) {
			/* reset pointer if all written read */
			log->r_off = log->w_off;
		}
		/* reset mode */
		log->serialFlag = SERIAL_FLAG_SERIAL;

		pr_debug(PRT_PREFIX "%s: isReadAll. count-len:%zu,r_off=%zu\n",
					__func__, count-len, log->r_off);
	} else {
		log->r_off = mld_offset(log->r_off + count);
	}

	return count;
}

/**
 * Reading log.
 * @param[in] file - pointer for file structure
 * @param[out] buf - read buffer
 * @param[in] count - read size
 * @param[in] pos - offset
 * @return Positive count on success, negative error code on failure.
 */
static ssize_t mld_read(struct file *file, char __user *buf, size_t count,
				loff_t *pos)
{
	struct mld_log *log = file->private_data;
	bool need_read;
	ssize_t ret;
	DEFINE_WAIT(wait);
	//pr_debug(PRT_PREFIX "%s: count[%zu].\n", __func__, count);

	if (unlikely(!log)) {
		pr_err(PRT_PREFIX "%s: private_data is null.\n", __func__);
		return -EBADF;
	}

	/* if read size is 0, return zero */
	if (unlikely(!count))
		return 0;

start:
	while (1) {
		prepare_to_wait(&log->wq, &wait, TASK_INTERRUPTIBLE);

		mutex_lock(&log->mutex);

		if (mld_isReadAll())
			need_read = (mld_readable_size() > 0);
		else
			need_read = (log->w_off != log->r_off);

		mutex_unlock(&log->mutex);
		if (need_read) {
			ret = 0;
			break;
		}
		if (file->f_flags & O_NONBLOCK) {
			pr_err(PRT_PREFIX "%s: f_flags O_NONBLOCK.\n",
							__func__);
			ret = -EAGAIN;
			break;
		}

		if (signal_pending(current)) {
			ret = -EINTR;
			break;
		}

		if (!need_read) {
			pr_err(PRT_PREFIX "%s: no readable data.\n", __func__);
			ret = -EINVAL;
			break;
		}

		//pr_debug(PRT_PREFIX "%s: while.\n", __func__);
		schedule();
	}

	//pr_debug(PRT_PREFIX "%s: finish_wait.\n", __func__);
	finish_wait(&log->wq, &wait);
	if (ret)
		return ret;

	mutex_lock(&log->mutex);

	/* is there still something to read or did we race? */
	if (unlikely((log->w_off == log->r_off) && !mld_isReadAll())) {
		mutex_unlock(&log->mutex);
		goto start;
	}

	//pr_debug(PRT_PREFIX "%s: do_read_log_to_user.\n", __func__);
	/* get exactly one entry from the log */
	ret = do_read_log_to_user(log, buf, count);
	if (ret > 0)
		log->w_alarm_allow = 1;

	mutex_unlock(&log->mutex);

	return ret;
}

/**
 * Writing out a payload of a segment.
 * @param[in] log - pointer for log management
 * @param[in] buf - write buffer
 * @param[in] count - write size
 * @return Positive count on success, negative error code on failure.
 */
static ssize_t do_write_log_from_user(struct mld_log *log,
			const void __user *buf, size_t count)
{
	size_t len;

	size_t sizedCount = mld_align(count + MLD_ALIGN_SIZE);
	size_t new_w_off = log->w_off + sizedCount;

	if (mld_isSerial()) {
		pr_debug(PRT_PREFIX "%s: isSerial. 1 r_offall:%zu,count=%zu,w_off=%zu\n",
					__func__, log->r_offall, count, log->w_off);

		/**
		 * before write shift r_offall to after w_off
		 * log->r_offall initially buff_size
		 * w_off + 4byte for a log size of serial
		 */
		while (log->r_offall < new_w_off)
			/* must align MLD_ALIGN_SIZE */
			log->r_offall += mld_size_buf(mld_offset(log->r_offall));

		/**
		 * temporary r_offall overflow than buff_size so in reading
		 * must use mld_offset(log->r_offall)
		 */
		if (log->buff_size <= new_w_off)
			log->r_offall = mld_offset(log->r_offall);

		/* write size must align MLD_ALIGN_SIZE */
		mld_size_buf(log->w_off) = sizedCount;
		log->w_off += MLD_ALIGN_SIZE;

		pr_debug(PRT_PREFIX "%s: isSerial. 2 r_offall:%zu,count=%zu,w_off=%zu\n",
					__func__, log->r_offall, count, log->w_off);
	}

	len = min(count, log->buff_size - log->w_off);
	if (len && copy_from_user(log->buffer + log->w_off, buf, len)) {
		pr_alert(PRT_PREFIX "%s: copy_from_user failure 1. count=%zu,w_off=%zu,len=%zu\n",
								__func__, count, log->w_off, len);
		return -EFAULT;
	}

	if (count != len) {
		if (copy_from_user(log->buffer, buf + len, count - len)) {
			pr_alert(PRT_PREFIX "%s: copy_from_user failure 2. count=%zu,w_off=%zu,len=%zu\n",
								__func__, count, log->w_off, len);
			return -EFAULT;
		}
	}

	if (mld_isSerial()) {
		log->w_off = mld_offset(new_w_off);
		count = sizedCount;
	} else {
		log->w_off = mld_offset(log->w_off + count);
	}
	return count;
}

/**
 * Writing log.
 * @param[in] file - pointer for file structure
 * @param[out] buf - write buffer
 * @param[in] count - write size
 * @param[in] pos - offset
 * @return Positive count on success, negative error code on failure.
 */
static ssize_t mld_write(struct file *file, const char __user *buf,
					size_t count, loff_t *pos)
{
	struct mld_log *log = file->private_data;
	size_t orig;
	ssize_t ret = 0;
	size_t sizedCount = mld_align(count + MLD_ALIGN_SIZE); // if serial

	if (unlikely(!log)) {
		pr_err(PRT_PREFIX "%s: private_data is null.\n", __func__);
		return -EBADF;
	}

	if (mld_isSerial() && sizedCount > log->buff_size) {
		pr_err(PRT_PREFIX "%s: count over size. serial buff_size:%zu,size info+count=%zu\n",
						__func__, log->buff_size, sizedCount);
		return -EMSGSIZE;
	}
	else if (unlikely(count > log->buff_size)) {
		pr_err(PRT_PREFIX "%s: count over size. cyclic buff_size:%zu,count=%zu\n",
						__func__, log->buff_size, count);
		return -EMSGSIZE;
	}

	/* if write size is 0, return zero */
	if (unlikely(!count))
		return 0;

	mutex_lock(&log->mutex);

	/* autofree serial buffer */
	if (mld_isSerial()) {
		while (mld_buff_space(log) < sizedCount) {
			/* drop one serial message */
			log->r_off = mld_offset(log->r_off + mld_size_buf(log->r_off));
		}
	} else
	/* cyclic buffer is full */
	if (unlikely(mld_buff_space(log) < count)) {
		if (log->w_alarm_allow) {
			log->w_alarm_allow = 0;
			pr_warn(PRT_PREFIX "%s: [%s] count over size. free_size:%zu,count=%zu\n",
						__func__, log->name, mld_buff_space(log), count);
		}
		mutex_unlock(&log->mutex);
		return -ENOSPC;
	}

	orig = log->w_off;

	/* write out payload for this segment */
	ret = do_write_log_from_user(log, buf, count);
	if (unlikely(ret < 0)) {
		log->w_off = orig;
		mutex_unlock(&log->mutex);
		return ret;
	}

	mutex_unlock(&log->mutex);

	/* wake up any blocked readers */
	wake_up_interruptible(&log->wq);

	return ret;
}

/**
 * Getting a pointer of a log management corresponding to a file name.
 * @param[in] name - file name
 * @return Pointer of a log management, or NULL if failed.
 */
static struct mld_log *get_log_from_filename(char *name)
{
	int i;

	for (i = 0; i < function_num; i++) {
		if (!strcmp(name, log_x[i].name))
			return &log_x[i];
	}
	return NULL;
}

/**
 * Opening file.
 * @param[in] inode - pointer for inode structure
 * @param[in] file - pointer for file structure
 * @return 0 on success, negative error code on failure.
 */
static int mld_open(struct inode *inode, struct file *file)
{
	struct mld_log *log;
	int ret;
	char *filename;

	pr_debug(PRT_PREFIX "open file=%s WR:%d RD:%d\n",
		file->f_path.dentry->d_iname,
		(file->f_mode & FMODE_WRITE) ? true : false,
		(file->f_mode & FMODE_READ) ? true : false);

	ret = nonseekable_open(inode, file);
	if (ret) {
		pr_err(PRT_PREFIX "%s: nonseekable_open failure. filename=%s\n",
					__func__, file->f_path.dentry->d_iname);
		return ret;
	}

	filename = file->f_path.dentry->d_iname;

	if (inode->i_rdev == MKDEV(MAJOR(logdog_major), 0)) {
		file->private_data = NULL;
	} else {
		log = get_log_from_filename(filename);
		if (!log) {
			pr_err(PRT_PREFIX "%s: get log failure. filename=%s\n",
							__func__, filename);
			return -ENODEV;
		}

		file->private_data = log;
	}

	return 0;
}

/**
 * Closing file.
 * @param[in] inode - pointer for inode structure
 * @param[in] file - pointer for file structure
 * @return 0 on success, negative error code on failure.
 */
static int mld_release(struct inode *inode, struct file *file)
{
	pr_debug(PRT_PREFIX "close file=%s WR:%d RD:%d\n",
		file->f_path.dentry->d_iname,
		(file->f_mode & FMODE_WRITE) ? true : false,
		(file->f_mode & FMODE_READ) ? true : false);

	return 0;
}

/**
 * Waiting for writing.
 * @param[in] file - pointer for file structure
 * @param[in] wait - wait specification
 * @return Positive device status on success, negative error code on failure.
 */
static unsigned int mld_poll(struct file *file, poll_table *wait)
{
	struct mld_log *log;
	unsigned int ret = POLLOUT | POLLWRNORM;

	if (!(file->f_mode & FMODE_READ))
		return ret;

	log = file->private_data;
	if (unlikely(!log))
		return ret;

	poll_wait(file, &log->wq, wait);

	mutex_lock(&log->mutex);
	if (mld_isReadAll()) {
		if (mld_readable_size() > 0)
			ret |= POLLIN | POLLRDNORM;
	} else {
		if (log->w_off != log->r_off)
			ret |= POLLIN | POLLRDNORM;
	}
	mutex_unlock(&log->mutex);

	return ret;
}

static long mld_ioctl(struct file *file, unsigned int cmd, unsigned long arg);

/**
 * Structure definition of file operation table
 */
static const struct file_operations mld_fops = {
	.owner = THIS_MODULE,
	.read = mld_read,
	.write = mld_write,
	.poll = mld_poll,
	.unlocked_ioctl = mld_ioctl,
#ifdef CONFIG_COMPAT
	.compat_ioctl = mld_ioctl,
#endif
	.open = mld_open,
	.release = mld_release,
};

/**
 * Initializing log management structure.
 * @param[in] log - pointer for log management
 * @param[in] name - file name
 * @param[in] buff_size - buffer size
 * @param[in] isSerial - is Serial log
 * @return Positive count on success, negative error code on failure.
 */
static int initialize_mld_log(int i, struct mld_log *log, char *name,
				int buff_size, bool isSerial)
{
	int err;

	wait_queue_head_t wq_tmp = __WAIT_QUEUE_HEAD_INITIALIZER(log->wq);
	struct mutex mutex_tmp = __MUTEX_INITIALIZER(log->mutex);

	if (isSerial)
		buff_size = mld_align(buff_size);

	log->buffer = kmalloc(buff_size, GFP_KERNEL);
	if (!log->buffer) {
		pr_alert(PRT_PREFIX "%s: kmalloc failure. name=%s,buff_size=%d\n",
						__func__, name, buff_size);
		return -ENOMEM;
	}

	strncpy(log->name, name, MLD_FILENAME_MAX - 1);
	log->name[MLD_FILENAME_MAX-1] = '\0';

	log->dev = device_create(logdog_funcs_class, NULL, MKDEV(MAJOR(logdog_major), i + 1), NULL, log->name);
	if (IS_ERR(log->dev)) {
		err = PTR_ERR(log->dev);
		pr_err("device_create failed: %d\n", err);
		return err;
	}

	log->wq = wq_tmp;
	log->mutex = mutex_tmp;
	log->w_off = 0;
	log->buff_size = buff_size;
	log->r_off = 0;
	log->w_alarm_allow = 1;
	if (isSerial) {
		log->serialFlag = SERIAL_FLAG_SERIAL;
		log->r_offall = log->buff_size;
		mld_size_buf(0) = 0;
	} else {
		log->serialFlag = 0;
		log->r_offall = 0;
	}

	return 0;
}

/**
 * Setting driver.
 * @param[in] config - pointer for log config
 * @return 0 on success, negative error code on failure.
 */
static long driver_setting(struct mld_configuration *config)
{
	long ret;
	int i;

	pid = config->pid;
	function_num = config->num;
	logdef_x = kmalloc(sizeof(struct mld_log_definition) * function_num,
								GFP_KERNEL);
	if (!logdef_x) {
		pr_alert(PRT_PREFIX "%s: kmalloc logdef_x failure. function_num=%d\n",
							__func__, function_num);
		return -ENOMEM;
	}

	if (copy_from_user(logdef_x, (int __user *)config->list, sizeof(struct mld_log_definition) * function_num)) {
		pr_alert(PRT_PREFIX "%s: copy_from_user logdef_x failure. function_num=%d\n", __func__,
											function_num);
		return -EFAULT;
	}

	log_x = kmalloc(sizeof(struct mld_log) * function_num, GFP_KERNEL);
	if (!log_x) {
		pr_alert(PRT_PREFIX "%s: driver_setting kmalloc log_x failure. function_num=%d\n", __func__,
											function_num);
		return -ENOMEM;
	}
	memset(log_x, 0, sizeof(struct mld_log) * function_num);

	for (i = 0; i < function_num; i++) {
		ret = initialize_mld_log(i, &log_x[i], logdef_x[i].filename,
			logdef_x[i].buff_size, logdef_x[i].is_serial);
		if (ret < 0)
			return ret;
	}

	return 0;
}

/**
 * I/O control
 * @param[in] file - pointer for file structure
 * @param[in] cmd - command type
 * @param[in,out] arg - pointer for a parameter
 * @return In case cmd = MLD_GET_READ_SIZE: Positive read size on success, negative error code on failure.
 * @return In case cmd = MLD_GET_LOG_DEF: 1 on success, 0 on driver not set, negative error code on failure.
 * @return In case cmd = otherwise: 0 on success, negative error code on failure.
 */
static long mld_ioctl(struct file *file, unsigned int cmd, unsigned long arg)
{
	long ret = -EINVAL;
	static struct mld_log_definition logdef;
	struct mld_log *log;
	struct siginfo info;
	struct task_struct *t;
	int i;
	static struct mld_configuration config;

	switch (cmd) {
	case MLD_SET_CONFIG:
		pr_debug(PRT_PREFIX "ioctl MLD_SET_CONFIG\n");
		if (!access_ok(VERIFY_READ, (void __user *)arg, _IOC_SIZE(cmd))) {
			pr_err(PRT_PREFIX "%s: MLD_SET_CONFIG access_ok failure.\n",
									__func__);
			ret = -EFAULT;
			break;
		}

		if (copy_from_user(&config, (int __user *)arg, sizeof(struct mld_configuration))) {
			pr_alert(PRT_PREFIX "%s: MLD_SET_CONFIG: copy_from_user failure.\n",
										__func__);
			return -EFAULT;
		}

		if (done_setconfig) {
			pr_debug(PRT_PREFIX "%s: MLD_SET_CONFIG setconfig done. old_pid=%d,new_pid=%d\n",
									__func__, pid, config.pid);
			pid = config.pid;
			ret = 0;
			break;
		}
		ret = driver_setting(&config);
		if (!ret)
			done_setconfig = true;
		break;

	case MLD_GET_LOG_DEF:
		pr_debug(PRT_PREFIX "ioctl MLD_GET_LOG_DEF\n");
		if (!done_setconfig) {
			ret = 0;
			break;
		}
		if (!access_ok(VERIFY_WRITE, (void __user *)arg, _IOC_SIZE(cmd))) {
			pr_err(PRT_PREFIX "%s: MLD_GET_LOG_DEF access_ok failure.\n",
									__func__);
			ret = -EFAULT;
			break;
		}

		if (copy_from_user(&logdef, (int __user *)arg, sizeof(struct mld_log_definition))) {
			pr_alert(PRT_PREFIX "%s: MLD_GET_LOG_DEF: copy_from_user failure.\n",
										__func__);
			return -EFAULT;
		}

		for (i = 0; i < function_num; i++) {
			if (logdef.id == logdef_x[i].id) {
				if (copy_to_user((int __user *)arg, &logdef_x[i], sizeof(struct mld_log_definition))) {
					pr_alert(PRT_PREFIX "%s: MLD_GET_LOG_DEF copy_to_user failure. i=%d\n",
												__func__, i);
					ret = -EFAULT;
				} else {
					ret = 1;
				}
				break;
			}
		}
		if (i == function_num) {
			pr_err(PRT_PREFIX "%s: MLD_GET_LOG_DEF input id failure. input_id=%d\n",
									__func__, logdef.id);
			ret = -ENODEV;
		}
		break;

	case MLD_GET_READ_SIZE:
		pr_debug(PRT_PREFIX "ioctl MLD_GET_READ_SIZE\n");
		log = file->private_data;
		if (unlikely(!log)) {
			pr_err(PRT_PREFIX "%s: MLD_GET_READ_SIZE private_data is null.\n",
										__func__);
			ret = -EBADF;
			break;
		}
		mutex_lock(&log->mutex);
		if (mld_isSerial() && mld_isReadAll()) {
			ret = mld_readable_size();
		} else {
			ret = mld_buff_count(log);
		}
		mutex_unlock(&log->mutex);
		break;

	case MLD_BACKUP_REQUEST:
		pr_debug(PRT_PREFIX "ioctl MLD_BACKUP_REQUEST\n");
		memset(&info, 0, sizeof(struct siginfo));
		info.si_signo = MLD_SIG_BACKUP;
		info.si_code = SI_QUEUE;
		info.si_int = arg;
		rcu_read_lock();
		t = pid_task(find_pid_ns(pid, &init_pid_ns), PIDTYPE_PID);
		rcu_read_unlock();
		if (t != NULL) {
			ret = send_sig_info(MLD_SIG_BACKUP, &info, t);
			if (ret < 0)
				pr_alert(PRT_PREFIX "%s: MLD_BACKUP_REQUEST send_sig_info failure. pid=%d\n",
											__func__, pid);
		} else {
			pr_alert(PRT_PREFIX "%s: MLD_BACKUP_REQUEST pid_task failure. pid=%d\n",
										__func__, pid);
			ret = -ESRCH;
		}
		break;

	case MLD_SET_READ_ALL:
	case MLD_SET_READ_AGAIN:
		pr_debug(PRT_PREFIX "ioctl MLD_SET_READ_ALL\n");
		log = file->private_data;
		if (unlikely(!log)) {
			pr_err(PRT_PREFIX "%s: MLD_SET_READ_ALL private_data is null.\n",
									__func__);
			ret = -EBADF;
			break;
		}
		if (mld_isSerial()) {
			ret = 0;
			mutex_lock(&log->mutex);
			if (cmd == MLD_SET_READ_ALL) {
				log->serialFlag = SERIAL_FLAG_READ_ALL;
			} else {
				log->serialFlag = SERIAL_FLAG_READ_AGAIN;
				if (mld_readable_size() <= 0) {
					pr_debug(PRT_PREFIX "%s: MLD_SET_READ_AGAIN cannot set.\n",
											__func__);
					/* reset because of never read */
					log->serialFlag = SERIAL_FLAG_SERIAL;
					ret = -1;
				}
				pr_debug(PRT_PREFIX "%s: MLD_SET_READ_AGAIN [%d].\n", __func__,
									log->serialFlag);
			}
			mutex_unlock(&log->mutex);
		}
		break;

	default:
		break;
	}

	pr_debug(PRT_PREFIX "ioctl %#x ret:%ld\n", cmd, ret);
	return ret;
}

/**
 * Initializing module.
 * @param[in] void
 * @return Positive count on success, negative error code on failure.
 */
static int mld_init(void)
{
	int err;

	logdog_funcs_class = NULL;
	function_num = 0;
	pid = 0;
	logdef_x = NULL;
	log_x = NULL;
	done_setconfig = false;

	err = alloc_chrdev_region(&logdog_major, 0, LOGDOG_NUM_DEVS, "logdog");
	if (err < 0) {
		pr_err(PRT_PREFIX "failed to allocate char dev region\n");
		goto out1;
	}

	cdev_init(&logdog_cdev, &mld_fops);
	logdog_cdev.owner = THIS_MODULE;

	err = cdev_add(&logdog_cdev, logdog_major, LOGDOG_NUM_DEVS);
	if (err < 0) {
		pr_err(PRT_PREFIX "cdev_add failed: %d\n", err);
		goto out2;
	}

	logdog_class = class_create(THIS_MODULE, "logdog");
	if (IS_ERR(logdog_class)) {
		err = PTR_ERR(logdog_class);
		pr_err("class_create failed: %d\n", err);
		goto out3;
	}

	logdog_dev = device_create(logdog_class, NULL, MKDEV(MAJOR(logdog_major), 0), NULL, MLD_CONFIG_NAME);
	if (IS_ERR(logdog_dev)) {
		err = PTR_ERR(logdog_dev);
		pr_err("device_create failed: %d\n", err);
		goto out4;
	}

	logdog_funcs_class = class_create(THIS_MODULE, "logdog_funcs");
	if (IS_ERR(logdog_class)) {
		err = PTR_ERR(logdog_class);
		pr_err("class_create failed: %d\n", err);
		goto out5;
	}

	return 0;

out5:
	device_destroy(logdog_class, MKDEV(MAJOR(logdog_major), 0));
out4:
	class_destroy(logdog_class);
out3:
	cdev_del(&logdog_cdev);
out2:
	unregister_chrdev_region(logdog_major, 1);
out1:
	return err;
}

/**
 * Exiting module.
 * @param[in] void
 * @return void
 */
static void mld_exit(void)
{
	int i;

	if (logdef_x)
		kfree(logdef_x);

	if (log_x) {
		for (i = 0; i < function_num; i++) {
			kfree(log_x[i].buffer);

			if (!IS_ERR_OR_NULL(log_x[i].dev))
				device_destroy(logdog_funcs_class, MKDEV(MAJOR(logdog_major), i + 1));
		}
		kfree(log_x);
	}

	class_destroy(logdog_funcs_class);
	device_destroy(logdog_class, MKDEV(MAJOR(logdog_major), 0));
	class_destroy(logdog_class);
	cdev_del(&logdog_cdev);
	unregister_chrdev_region(logdog_major, 1);
}

module_init(mld_init);
module_exit(mld_exit);
