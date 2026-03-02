package com.zdy.zhaocaibao;

import com.zdy.zhaocaibao.common.ApplicationStatus;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ApplicationStatus 状态流转测试
 */
public class ApplicationStatusTest {

    @Test
    public void testGetNextValidStatus() {
        // 测试已投递状态的合法下一状态
        Integer[] appliedNext = ApplicationStatus.getNextValidStatus(ApplicationStatus.APPLIED);
        Set<Integer> appliedExpected = new HashSet<>(Arrays.asList(
            ApplicationStatus.SCREEN_PASSED,
            ApplicationStatus.SCREEN_FAILED,
            ApplicationStatus.REJECTED
        ));
        assertEquals(appliedExpected, new HashSet<>(Arrays.asList(appliedNext)));

        // 测试初筛通过状态的合法下一状态
        Integer[] screenPassedNext = ApplicationStatus.getNextValidStatus(ApplicationStatus.SCREEN_PASSED);
        Set<Integer> screenPassedExpected = new HashSet<>(Arrays.asList(
            ApplicationStatus.INTERVIEW_PENDING,
            ApplicationStatus.REJECTED
        ));
        assertEquals(screenPassedExpected, new HashSet<>(Arrays.asList(screenPassedNext)));

        // 测试待面试状态的合法下一状态
        Integer[] interviewPendingNext = ApplicationStatus.getNextValidStatus(ApplicationStatus.INTERVIEW_PENDING);
        Set<Integer> interviewPendingExpected = new HashSet<>(Arrays.asList(
            ApplicationStatus.INTERVIEWING,
            ApplicationStatus.CANCELLED
        ));
        assertEquals(interviewPendingExpected, new HashSet<>(Arrays.asList(interviewPendingNext)));

        // 测试面试中状态的合法下一状态
        Integer[] interviewingNext = ApplicationStatus.getNextValidStatus(ApplicationStatus.INTERVIEWING);
        Set<Integer> interviewingExpected = new HashSet<>(Arrays.asList(
            ApplicationStatus.INTERVIEW_PASSED,
            ApplicationStatus.INTERVIEW_FAILED
        ));
        assertEquals(interviewingExpected, new HashSet<>(Arrays.asList(interviewingNext)));

        // 测试面试通过状态的合法下一状态
        Integer[] interviewPassedNext = ApplicationStatus.getNextValidStatus(ApplicationStatus.INTERVIEW_PASSED);
        Set<Integer> interviewPassedExpected = new HashSet<>(Arrays.asList(
            ApplicationStatus.OFFERED,
            ApplicationStatus.REJECTED
        ));
        assertEquals(interviewPassedExpected, new HashSet<>(Arrays.asList(interviewPassedNext)));

        // 测试已发offer状态的合法下一状态
        Integer[] offeredNext = ApplicationStatus.getNextValidStatus(ApplicationStatus.OFFERED);
        Set<Integer> offeredExpected = new HashSet<>(Arrays.asList(
            ApplicationStatus.HIRED,
            ApplicationStatus.REJECTED
        ));
        assertEquals(offeredExpected, new HashSet<>(Arrays.asList(offeredNext)));

        // 测试最终状态没有合法下一状态
        assertArrayEquals(new Integer[0], ApplicationStatus.getNextValidStatus(ApplicationStatus.REJECTED));
        assertArrayEquals(new Integer[0], ApplicationStatus.getNextValidStatus(ApplicationStatus.HIRED));
        assertArrayEquals(new Integer[0], ApplicationStatus.getNextValidStatus(ApplicationStatus.CANCELLED));
    }

    @Test
    public void testIsFinalStatus() {
        assertTrue(ApplicationStatus.isFinalStatus(ApplicationStatus.REJECTED));
        assertTrue(ApplicationStatus.isFinalStatus(ApplicationStatus.HIRED));
        assertTrue(ApplicationStatus.isFinalStatus(ApplicationStatus.CANCELLED));

        assertFalse(ApplicationStatus.isFinalStatus(ApplicationStatus.APPLIED));
        assertFalse(ApplicationStatus.isFinalStatus(ApplicationStatus.SCREEN_PASSED));
        assertFalse(ApplicationStatus.isFinalStatus(ApplicationStatus.INTERVIEW_PENDING));
        assertFalse(ApplicationStatus.isFinalStatus(ApplicationStatus.INTERVIEWING));
        assertFalse(ApplicationStatus.isFinalStatus(ApplicationStatus.INTERVIEW_PASSED));
        assertFalse(ApplicationStatus.isFinalStatus(ApplicationStatus.OFFERED));
    }

    @Test
    public void testGetStatusText() {
        assertEquals("已投递", ApplicationStatus.getStatusText(ApplicationStatus.APPLIED));
        assertEquals("初筛通过", ApplicationStatus.getStatusText(ApplicationStatus.SCREEN_PASSED));
        assertEquals("待面试", ApplicationStatus.getStatusText(ApplicationStatus.INTERVIEW_PENDING));
        assertEquals("面试中", ApplicationStatus.getStatusText(ApplicationStatus.INTERVIEWING));
        assertEquals("面试通过", ApplicationStatus.getStatusText(ApplicationStatus.INTERVIEW_PASSED));
        assertEquals("已发offer", ApplicationStatus.getStatusText(ApplicationStatus.OFFERED));
        assertEquals("已录用", ApplicationStatus.getStatusText(ApplicationStatus.HIRED));
        assertEquals("已拒绝", ApplicationStatus.getStatusText(ApplicationStatus.REJECTED));
        assertEquals("已取消", ApplicationStatus.getStatusText(ApplicationStatus.CANCELLED));
        assertEquals("未知状态", ApplicationStatus.getStatusText(999));
        assertEquals("未知状态", ApplicationStatus.getStatusText(null));
    }

    @Test
    public void testGetStatusTagType() {
        assertEquals("primary", ApplicationStatus.getStatusTagType(ApplicationStatus.APPLIED));
        assertEquals("success", ApplicationStatus.getStatusTagType(ApplicationStatus.SCREEN_PASSED));
        assertEquals("warning", ApplicationStatus.getStatusTagType(ApplicationStatus.INTERVIEW_PENDING));
        assertEquals("warning", ApplicationStatus.getStatusTagType(ApplicationStatus.INTERVIEWING));
        assertEquals("success", ApplicationStatus.getStatusTagType(ApplicationStatus.INTERVIEW_PASSED));
        assertEquals("success", ApplicationStatus.getStatusTagType(ApplicationStatus.OFFERED));
        assertEquals("success", ApplicationStatus.getStatusTagType(ApplicationStatus.HIRED));
        assertEquals("danger", ApplicationStatus.getStatusTagType(ApplicationStatus.REJECTED));
        assertEquals("info", ApplicationStatus.getStatusTagType(ApplicationStatus.CANCELLED));
        assertEquals("info", ApplicationStatus.getStatusTagType(999));
        assertEquals("info", ApplicationStatus.getStatusTagType(null));
    }
}