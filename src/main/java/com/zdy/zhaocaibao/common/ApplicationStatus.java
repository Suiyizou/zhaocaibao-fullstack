package com.zdy.zhaocaibao.common;

/**
 * 申请状态常量类
 * 统一管理投递申请的状态流转
 */
public class ApplicationStatus {

    // 投递状态
    public static final int APPLIED = 1;          // 已投递/待筛选
    public static final int SCREEN_PASSED = 2;    // 初筛通过
    public static final int SCREEN_FAILED = 3;    // 初筛不通过

    // 面试相关状态
    public static final int INTERVIEW_PENDING = 4; // 待面试（已安排面试）
    public static final int INTERVIEWING = 5;      // 面试中（面试进行中）
    public static final int INTERVIEW_PASSED = 6;  // 面试通过
    public static final int INTERVIEW_FAILED = 7;  // 面试不通过

    // 录用相关状态
    public static final int OFFERED = 8;          // 已发offer
    public static final int REJECTED = 9;         // 已拒绝（最终状态）
    public static final int HIRED = 10;           // 已录用（最终状态）

    // 其他状态
    public static final int CANCELLED = 11;       // 已取消（应聘者取消）

    /**
     * 获取状态文本描述
     */
    public static String getStatusText(Integer status) {
        if (status == null) return "未知状态";

        switch (status) {
            case APPLIED: return "已投递";
            case SCREEN_PASSED: return "初筛通过";
            case SCREEN_FAILED: return "初筛不通过";
            case INTERVIEW_PENDING: return "待面试";
            case INTERVIEWING: return "面试中";
            case INTERVIEW_PASSED: return "面试通过";
            case INTERVIEW_FAILED: return "面试不通过";
            case OFFERED: return "已发offer";
            case REJECTED: return "已拒绝";
            case HIRED: return "已录用";
            case CANCELLED: return "已取消";
            default: return "未知状态";
        }
    }

    /**
     * 获取状态对应的Element Plus标签类型
     */
    public static String getStatusTagType(Integer status) {
        if (status == null) return "info";

        switch (status) {
            case APPLIED: return "primary";
            case SCREEN_PASSED: return "success";
            case SCREEN_FAILED: return "info";
            case INTERVIEW_PENDING: return "warning";
            case INTERVIEWING: return "warning";
            case INTERVIEW_PASSED: return "success";
            case INTERVIEW_FAILED: return "info";
            case OFFERED: return "success";
            case REJECTED: return "danger";
            case HIRED: return "success";
            case CANCELLED: return "info";
            default: return "info";
        }
    }

    /**
     * 检查是否为最终状态（不可再流转）
     */
    public static boolean isFinalStatus(Integer status) {
        return status == REJECTED || status == HIRED || status == CANCELLED;
    }

    /**
     * 获取状态流转的合法下一状态
     */
    public static Integer[] getNextValidStatus(Integer currentStatus) {
        if (currentStatus == null) return new Integer[0];

        switch (currentStatus) {
            case APPLIED:
                return new Integer[]{SCREEN_PASSED, SCREEN_FAILED, REJECTED};
            case SCREEN_PASSED:
                return new Integer[]{INTERVIEW_PENDING, REJECTED};
            case INTERVIEW_PENDING:
                return new Integer[]{INTERVIEWING, CANCELLED};
            case INTERVIEWING:
                return new Integer[]{INTERVIEW_PASSED, INTERVIEW_FAILED};
            case INTERVIEW_PASSED:
                return new Integer[]{OFFERED, REJECTED};
            case OFFERED:
                return new Integer[]{HIRED, REJECTED};
            default:
                return new Integer[0];
        }
    }
}