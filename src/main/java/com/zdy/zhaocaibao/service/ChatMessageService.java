package com.zdy.zhaocaibao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.entity.*;
import com.zdy.zhaocaibao.mapper.ChatMessageMapper;
import com.zdy.zhaocaibao.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天消息服务 - 使用数据库存储
 */
@Service
public class ChatMessageService {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private IChatSessionService chatSessionService;

    @Autowired
    private IEnterpriseService enterpriseService;

    @Autowired
    private IJobPostService jobPostService;

    @Autowired
    private IApplicationRecordService applicationRecordService;

    @Autowired
    private ISysUserService sysUserService;

    // 用户在线状态，key 为 userId
    private final Map<Long, Boolean> userOnlineStatus = new ConcurrentHashMap<>();

    /**
     * 发送消息
     */
    public ChatMessage sendMessage(Long senderId, String senderName, Long receiverId,
                                   Long jobId, String jobTitle, String content) {
        // 创建消息
        ChatMessage message = new ChatMessage("SEND_MSG", senderId, senderName, content, LocalDateTime.now());
        message.setReceiverId(receiverId);
        message.setJobId(jobId);
        message.setJobTitle(jobTitle);
        message.setSendTime(LocalDateTime.now());

        // 保存到数据库
        chatMessageMapper.insert(message);

        // 更新会话的最后一条消息
        ChatSession session = chatSessionService.getByUserIdAndJobId(senderId, jobId);
        if (session != null) {
            chatSessionService.updateLastMessage(session.getId(), content);
        }

        return message;
    }

    /**
     * 获取聊天记录
     */
    public List<ChatMessage> getMessages(Long userId1, Long userId2, Long jobId, int limit) {
        System.out.println("=== [getMessages] 查询聊天记录：userId1=" + userId1 + ", userId2=" + userId2 + ", jobId=" + jobId);
        List<ChatMessage> result = chatMessageMapper.getMessages(userId1, userId2, jobId, limit);
        System.out.println("=== [getMessages] 查询结果数量：" + (result != null ? result.size() : 0));
        return result;
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        return userOnlineStatus.getOrDefault(userId, false);
    }

    /**
     * 设置用户在线状态
     */
    public void setUserOnline(Long userId, boolean online) {
        userOnlineStatus.put(userId, online);
    }

    /**
     * 获取未读消息数量
     */
    public int getUnreadCount(Long currentUserId, Long otherUserId, Long jobId) {
        return chatMessageMapper.getUnreadCount(currentUserId, otherUserId, jobId);
    }

    /**
     * 标记消息为已读
     */
    public void markAsRead(Long currentUserId, Long otherUserId, Long jobId) {
        chatMessageMapper.markAsRead(currentUserId, otherUserId, jobId);
    }

    /**
     * 获取聊天列表（基于会话记录）
     * 根据用户角色返回正确的聊天对象信息：
     * - 求职者 (APPLICANT): 显示企业信息（企业名称、Logo）
     * - 企业用户 (ENTERPRISE): 显示求职者信息（求职者姓名、头像）
     */
    public Map<String, Object> getChatList(Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> chats = new ArrayList<>();

        // 获取当前用户角色
        SysUser currentUser = sysUserService.getById(userId);
        String role = currentUser != null ? currentUser.getRole() : "";

        // 获取用户的会话列表
        List<ChatSession> sessions = chatSessionService.getSessionsByUserId(userId);

        for (ChatSession session : sessions) {
            Map<String, Object> chatInfo = new HashMap<>();

            // 确定对方用户 ID
            Long otherUserId = session.getUserId1().equals(userId) ? session.getUserId2() : session.getUserId1();

            chatInfo.put("userId", otherUserId);  // 对方用户 ID
            chatInfo.put("jobId", session.getJobId());
            chatInfo.put("enterpriseId", session.getEnterpriseId());
            chatInfo.put("jobTitle", session.getJobTitle());
            chatInfo.put("lastMessage", session.getLastMessage());
            chatInfo.put("lastMessageTime", session.getLastMessageTime());

            // 根据用户角色设置聊天对象信息
            if ("APPLICANT".equals(role)) {
                // 求职者视角：聊天对象是企业
                chatInfo.put("enterpriseName", session.getEnterpriseName());
                chatInfo.put("enterpriseLogo", session.getEnterpriseLogo());
                chatInfo.put("avatarType", "enterprise");
            } else {
                // 企业用户视角：聊天对象是求职者
                chatInfo.put("avatarType", "applicant");
                chatInfo.put("applicantId", session.getApplicantId());
                chatInfo.put("applicantName", session.getApplicantName());
                chatInfo.put("applicantAvatar", session.getApplicantAvatar());
                chatInfo.put("enterpriseName", session.getEnterpriseName());
                chatInfo.put("enterpriseLogo", session.getEnterpriseLogo());
            }

            // 计算未读消息数
            chatInfo.put("unreadCount", getUnreadCount(userId, otherUserId, session.getJobId()));

            // 检查对方是否在线
            chatInfo.put("online", isUserOnline(otherUserId));

            chats.add(chatInfo);
        }

        // 按最后消息时间排序
        chats.sort((a, b) -> {
            Object timeA = a.get("lastMessageTime");
            Object timeB = b.get("lastMessageTime");
            if (timeA == null) return 1;
            if (timeB == null) return -1;
            return ((LocalDateTime) timeB).compareTo((LocalDateTime) timeA);
        });

        result.put("chats", chats);
        result.put("totalCount", chats.size());

        return result;
    }

    /**
     * 获取或创建会话
     */
    public ChatSession getOrCreateSession(Long applicantId, Long enterpriseUserId, Long jobId,
                                          String jobTitle, Long enterpriseId,
                                          String enterpriseName, String enterpriseLogo) {
        return chatSessionService.getOrCreateSession(
                applicantId, enterpriseUserId, jobId, jobTitle,
                enterpriseId, enterpriseName, enterpriseLogo);
    }

    /**
     * 基于投递记录创建或获取聊天会话
     */
    public ChatSession createSessionFromApplication(Long applicantId, Long jobId) {
        // 获取职位信息
        JobPost jobPost = jobPostService.getById(jobId);
        if (jobPost == null) {
            return null;
        }

        // 获取企业信息
        Enterprise enterprise = enterpriseService.getById(jobPost.getEnterpriseId());
        if (enterprise == null) {
            return null;
        }

        // 创建或获取会话（使用企业 userId）
        return chatSessionService.getOrCreateSession(
                applicantId,
                enterprise.getUserId(),
                jobId,
                jobPost.getTitle(),
                enterprise.getId(),
                enterprise.getName(),
                enterprise.getLogo()
        );
    }

    /**
     * 获取联系人列表（基于投递记录）
     * 根据用户角色返回不同的联系人信息：
     * - 求职者 (APPLICANT): 返回企业列表
     * - 企业用户 (ENTERPRISE): 返回投递该职位的求职者列表
     */
    public List<Map<String, Object>> getContactsByApplications(Long userId) {
        System.out.println("=== 加载联系人列表，userId=" + userId);
        List<Map<String, Object>> contacts = new ArrayList<>();

        // 获取当前用户角色
        SysUser currentUser = sysUserService.getById(userId);
        String role = currentUser != null ? currentUser.getRole() : "";

        if ("ENTERPRISE".equals(role)) {
            // 企业用户视角：获取投递该企业职位的求职者列表
            return getContactsForEnterprise(userId);
        } else {
            // 求职者视角：获取已投递的企业列表
            return getContactsForApplicant(userId);
        }
    }

    /**
     * 获取企业用户的联系人列表（投递该企业职位的求职者）
     */
    private List<Map<String, Object>> getContactsForEnterprise(Long enterpriseUserId) {
        List<Map<String, Object>> contacts = new ArrayList<>();

        // 获取企业信息
        LambdaQueryWrapper<Enterprise> enterpriseQuery = new LambdaQueryWrapper<>();
        enterpriseQuery.eq(Enterprise::getUserId, enterpriseUserId);
        List<Enterprise> enterprises = enterpriseService.list(enterpriseQuery);

        if (enterprises.isEmpty()) {
            return contacts;
        }

        // 获取这些企业的职位
        List<Long> enterpriseIds = enterprises.stream().map(Enterprise::getId).toList();
        LambdaQueryWrapper<JobPost> jobQuery = new LambdaQueryWrapper<>();
        jobQuery.in(JobPost::getEnterpriseId, enterpriseIds);
        List<JobPost> jobs = jobPostService.list(jobQuery);

        if (jobs.isEmpty()) {
            return contacts;
        }

        List<Long> jobIds = jobs.stream().map(JobPost::getId).toList();

        // 获取投递记录
        LambdaQueryWrapper<ApplicationRecord> appQuery = new LambdaQueryWrapper<>();
        appQuery.in(ApplicationRecord::getJobId, jobIds);
        List<ApplicationRecord> applications = applicationRecordService.list(appQuery);

        // 按求职者分组
        Map<Long, List<ApplicationRecord>> groupedByApplicant = applications.stream()
                .collect(java.util.stream.Collectors.groupingBy(ApplicationRecord::getApplicantId));

        for (Map.Entry<Long, List<ApplicationRecord>> entry : groupedByApplicant.entrySet()) {
            Long applicantId = entry.getKey();
            List<ApplicationRecord> applicantApps = entry.getValue();

            // 获取求职者信息
            SysUser applicant = sysUserService.getById(applicantId);
            if (applicant != null) {
                Map<String, Object> contact = new HashMap<>();
                contact.put("userId", applicantId);
                contact.put("userName", applicant.getNickname());
                contact.put("userAvatar", applicant.getAvatar());
                contact.put("jobId", applicantApps.get(0).getJobId());

                // 获取职位信息
                JobPost job = jobPostService.getById(applicantApps.get(0).getJobId());
                if (job != null) {
                    contact.put("jobTitle", job.getTitle());
                }

                contacts.add(contact);
            }
        }

        return contacts;
    }

    /**
     * 获取求职者的联系人列表（已投递的企业）
     */
    private List<Map<String, Object>> getContactsForApplicant(Long userId) {
        List<Map<String, Object>> contacts = new ArrayList<>();

        // 查询用户的投递记录
        LambdaQueryWrapper<ApplicationRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApplicationRecord::getApplicantId, userId);

        List<ApplicationRecord> applications = applicationRecordService.list(queryWrapper);
        System.out.println("=== 投递记录数量：" + applications.size());

        Set<Long> processedEnterpriseIds = new HashSet<>();

        for (ApplicationRecord application : applications) {
            Long enterpriseId = application.getEnterpriseId();
            System.out.println("=== 处理企业 ID: " + enterpriseId);

            // 避免重复
            if (processedEnterpriseIds.contains(enterpriseId)) {
                continue;
            }
            processedEnterpriseIds.add(enterpriseId);

            // 获取企业信息
            Enterprise enterprise = enterpriseService.getById(enterpriseId);
            if (enterprise != null) {
                System.out.println("=== 企业名称：" + enterprise.getName());
                Map<String, Object> contact = new HashMap<>();
                contact.put("enterpriseId", enterprise.getId());
                contact.put("enterpriseName", enterprise.getName());
                contact.put("enterpriseLogo", enterprise.getLogo());
                contact.put("userId", enterprise.getUserId());

                // 获取该企业的职位
                LambdaQueryWrapper<JobPost> jobQuery = new LambdaQueryWrapper<>();
                jobQuery.eq(JobPost::getEnterpriseId, enterpriseId);
                List<JobPost> jobs = jobPostService.list(jobQuery);
                System.out.println("=== 企业职位数量：" + jobs.size());

                if (!jobs.isEmpty()) {
                    contact.put("jobId", jobs.get(0).getId());
                    contact.put("jobTitle", jobs.get(0).getTitle());
                    contacts.add(contact);
                }
            } else {
                System.out.println("=== 企业不存在 ID: " + enterpriseId);
            }
        }

        System.out.println("=== 返回联系人数量：" + contacts.size());
        return contacts;
    }
}
