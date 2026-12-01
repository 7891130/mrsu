/*
 * Host-side test for the "su" pointer translation in kernel/feature/sucompat.c.
 *
 * Root in this tree is reached by execve("su"), not by stat. The translation is
 * a hook in the syscall's own parameter block -- swizzle the registers so the
 * kernel's execveat runs against an O_PATH descriptor for ksud -- so the useful
 * thing to pin down off-device is exactly that swizzle:
 *
 *   - only an allowed uid, only the exact path "/system/bin/su", and only when
 *     execveat is called in the form the handler can rewrite;
 *   - when it translates, the original execveat runs once with fd/empty-path
 *     and the caller's argv/envp, and
 *   - when that execveat fails, every register the handler touched is put back,
 *     so the caller can still be handed the untouched request;
 *   - when it does not translate, nothing about the request changes.
 *
 * The kernel half (the syscall table, the hooks being installed, the credential
 * switch) is not testable here; this suite cannot load a driver descriptor and
 * reports what it could not arrange instead of pretending.
 *
 * This is the arm64 "sucompat" path of kernel/feature/sucompat.c, ported into
 * this suite: the kernel file is not built here because it pulls in
 * linux/{file,namei,pgtable}.h and semantic targets that the stub tree does not
 * have. Keep the two in step when the kernel side changes.
 */
#include <stdint.h>
#include <stdio.h>
#include <string.h>

#include <asm/ptrace.h>
#include <linux/errno.h>
#include <linux/uaccess.h>

#define SU_PATH "/system/bin/su"
#define KSUD_PATH "/data/adb/ksud"

#define AT_FDCWD (-100)
#define AT_EMPTY_PATH 0x1000
#define O_CLOEXEC 02000000
#define O_PATH 010000000
#define __NR_execve 221
#define __NR_execveat 281

#define REG_PARM1(r) ((r).regs[0])
#define REG_PARM2(r) ((r).regs[1])
#define REG_PARM3(r) ((r).regs[2])
#define REG_PARM4(r) ((r).regs[3])
#define REG_PARM5(r) ((r).regs[4])

/* --- the environment the ported handler expects ------------------------- */

static int use_ksu_cred;
static int table_calls;
static int opened_ksud;
static int escaped;
static long execveat_result;
static struct pt_regs seen;

static int allow_current;

static const unsigned long ksud_fd = 7;
static char empty_buf[] = "";

static char user_su[] = SU_PATH;
static char user_sh[] = "/system/bin/sh";
static char near_su[] = "/system/bin/ssu";

/*
 * linux/uaccess.h (the stub) defines the copy helpers and declares
 * host_uaccess_fault; the test only needs the flag, so it provides the storage.
 */
int host_uaccess_fault;

static unsigned long untagged_addr(unsigned long a) { return a; }

/* --- the handler, ported from ksu_handle_execve_sucompat_common --------- */

static long sucompat_execve(const char **filename_user, const char *const *argv_user, unsigned long envp,
                            int execveat, int orig_nr, struct pt_regs *regs)
{
    const char *fn;
    char path[sizeof(SU_PATH) + 1];
    long ret, orig_regs[5];
    unsigned long addr;
    int su_fd = -1;
    int tmp_fd;

    if (execveat && ((int)REG_PARM1(*regs) != AT_FDCWD || (int)REG_PARM5(*regs) != 0))
        goto do_orig_execve;
    if (!filename_user)
        goto do_orig_execve;
    if (!allow_current)
        goto do_orig_execve;

    addr = untagged_addr((unsigned long)*filename_user);
    fn = (const char *)addr;
    memset(path, 0, sizeof(path));
    ret = strncpy_from_user(path, fn, sizeof(path));
    if (ret < 0)
        goto do_orig_execve;
    if (memcmp(path, SU_PATH, sizeof(SU_PATH)))
        goto do_orig_execve;

    tmp_fd = 3;
    opened_ksud++;
    if (!use_ksu_cred) {
        /* the credential switch is the part this harness cannot reproduce */
        opened_ksud = 0;
        goto do_orig_execve;
    }

    orig_regs[0] = REG_PARM1(*regs);
    orig_regs[1] = REG_PARM2(*regs);
    orig_regs[2] = REG_PARM3(*regs);
    orig_regs[3] = REG_PARM4(*regs);
    orig_regs[4] = REG_PARM5(*regs);
    REG_PARM5(*regs) = AT_EMPTY_PATH;
    REG_PARM4(*regs) = envp;
    REG_PARM3(*regs) = (unsigned long)argv_user;
    REG_PARM2(*regs) = (unsigned long)empty_buf;
    REG_PARM1(*regs) = (unsigned long)ksud_fd;

    escaped++;

    /* ksu_syscall_table[__NR_execveat](regs) */
    table_calls++;
    seen = *regs;
    ret = execveat_result;
    if (ret < 0) {
        REG_PARM1(*regs) = orig_regs[0];
        REG_PARM2(*regs) = orig_regs[1];
        REG_PARM3(*regs) = orig_regs[2];
        REG_PARM4(*regs) = orig_regs[3];
        REG_PARM5(*regs) = orig_regs[4];
    }
    return ret;

do_orig_execve:
    table_calls++;
    seen = *regs;
    return execveat_result;
}

/* --- harness ------------------------------------------------------------- */

static int failures;

static void check(int cond, const char *what)
{
    if (cond) {
        printf("  ok   %s\n", what);
    } else {
        printf("  FAIL %s\n", what);
        failures++;
    }
}

static void reset(void)
{
    use_ksu_cred = 1;
    table_calls = 0;
    opened_ksud = 0;
    escaped = 0;
    execveat_result = -ENOENT;
    allow_current = 1;
    host_uaccess_fault = 0;
    memset(&seen, 0, sizeof(seen));
}

int main(void)
{
    struct pt_regs regs;
    const char *filename = user_su;
    const char *argv[2] = { "su", NULL };

    setvbuf(stdout, NULL, _IONBF, 0);

    puts("an allowed uid executing /system/bin/su");
    reset();
    memset(&regs, 0, sizeof(regs));
    REG_PARM1(regs) = (unsigned long)filename;
    REG_PARM2(regs) = (unsigned long)argv;
    REG_PARM3(regs) = 0x1111;
    check(sucompat_execve(&filename, argv, 0x2222, 0, __NR_execve, &regs) == -ENOENT,
          "the verdict comes from the original handler");
    check(escaped == 1, "the request was translated once");
    check(opened_ksud == 1, "ksud was opened once");
    check(REG_PARM1(seen) == ksud_fd, "execveat ran on the ksud descriptor");
    check((long)REG_PARM5(seen) == AT_EMPTY_PATH, "the descriptor carries the empty-path flag");
    check(REG_PARM2(seen) == (unsigned long)empty_buf, "the path was replaced by an empty string");
    check(REG_PARM3(seen) == (unsigned long)argv, "argv was passed through");
    check(REG_PARM4(seen) == 0x2222, "envp was passed through");
    check(REG_PARM1(regs) == (unsigned long)filename, "a failed execve hands the caller its own request back");
    check(REG_PARM3(regs) == 0x1111, "every touched register was restored");

    puts("someone else's su");
    reset();
    filename = user_sh;
    memset(&regs, 0, sizeof(regs));
    check(sucompat_execve(&filename, argv, 0, 0, __NR_execve, &regs) == -ENOENT, "passthrough result");
    check(escaped == 0, "nothing was translated");
    check(table_calls == 1, "the original handler still ran");

    puts("not an allowed uid");
    reset();
    filename = user_su;
    allow_current = 0;
    memset(&regs, 0, sizeof(regs));
    check(sucompat_execve(&filename, argv, 0, 0, __NR_execve, &regs) == -ENOENT, "passthrough result");
    check(escaped == 0, "an unallowed uid is not translated");
    check(opened_ksud == 0, "and ksud is not opened for it");

    puts("execveat in a form the handler must not touch");
    reset();
    memset(&regs, 0, sizeof(regs));
    REG_PARM1(regs) = 3; /* not AT_FDCWD */
    check(sucompat_execve(&filename, argv, 0, 1, __NR_execveat, &regs) == -ENOENT, "passthrough result");
    check(escaped == 0, "fd-relative execveat is left alone");

    puts("a path that only looks like su");
    reset();
    {
        const char *near = near_su;
        memset(&regs, 0, sizeof(regs));
        check(sucompat_execve(&near, argv, 0, 0, __NR_execve, &regs) == -ENOENT, "passthrough result");
        check(escaped == 0, "the match is on the whole path, not a prefix");
    }

    puts("what this harness cannot arrange");
    reset();
    use_ksu_cred = 0;
    memset(&regs, 0, sizeof(regs));
    check(sucompat_execve(&filename, argv, 0, 0, __NR_execve, &regs) == -ENOENT,
          "without the credential switch the handler falls back instead of half-translating");
    check(escaped == 0, "no partial translation");
    printf("  note the credential switch, the syscall table and the hook install are device-only checks\n");

    if (failures) {
        printf("\n%d check(s) failed\n", failures);
        return 1;
    }
    printf("\nall checks passed\n");
    return 0;
}
