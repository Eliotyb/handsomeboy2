package com.kindergarten.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kindergarten.common.core.domain.AjaxResult;
import com.kindergarten.entity.Message;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private List<Message> getDemoMessages() {
        List<Message> messages = new ArrayList<>();

        Message m1 = new Message();
        m1.setId(1L); m1.setType("private"); m1.setSenderName("王小明家长");
        m1.setTitle("家长私信"); m1.setContent("张老师您好，小明今天早上有点咳嗽...");
        m1.setIsRead(false); m1.setCreateTime(LocalDateTime.now().minusMinutes(15));
        messages.add(m1);

        Message m2 = new Message();
        m2.setId(2L); m2.setType("system"); m2.setSenderName("系统自动提醒");
        m2.setSenderAvatar("/static/icons/system-avatar.png");
        m2.setTitle("系统提醒"); m2.setContent("考勤异常：向阳班 李子轩 今日尚...");
        m2.setIsRead(false); m2.setCreateTime(LocalDateTime.now().minusMinutes(48));
        messages.add(m2);

        Message m3 = new Message();
        m3.setId(3L); m3.setType("notice"); m3.setSenderName("园务管理处");
        m3.setSenderAvatar("/static/icons/admin-avatar.png");
        m3.setTitle("公告通知"); m3.setContent("关于【春季运动会】志愿者家长招募工...");
        m3.setIsRead(true); m3.setReadTime(LocalDateTime.now().minusHours(10));
        m3.setCreateTime(LocalDateTime.now().minusHours(32));
        messages.add(m3);

        Message m4 = new Message();
        m4.setId(4L); m4.setType("health"); m4.setSenderName("校医室");
        m4.setSenderAvatar("/static/icons/doctor-avatar.png");
        m4.setTitle("健康晨检"); m4.setContent("近期流感频发，请各班加强通风换气...");
        m4.setIsRead(false); m4.setCreateTime(LocalDateTime.now().minusHours(9));
        messages.add(m4);

        Message m5 = new Message();
        m5.setId(5L); m5.setType("private"); m5.setSenderName("陈思佳妈妈");
        m5.setTitle("已回复"); m5.setContent("好的，谢谢张老师，明天准时带佳佳来园");
        m5.setIsRead(true); m5.setReadTime(LocalDateTime.now().minusHours(12));
        m5.setCreateTime(LocalDateTime.now().minusHours(24));
        messages.add(m5);

        return messages;
    }

    @GetMapping("/list")
    public AjaxResult list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "all") String type) {

        try {
            List<Message> allMessages = getDemoMessages();

            if (type != null && !"all".equals(type)) {
                allMessages.removeIf(m -> !type.equals(m.getType()));
            }

            allMessages.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

            int total = allMessages.size();
            int fromIndex = (page - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<Message> pageList = fromIndex < total ? allMessages.subList(fromIndex, toIndex) : new ArrayList<>();

            Map<String, Object> data = new HashMap<>();
            data.put("list", pageList);
            data.put("total", total);
            data.put("unreadCount", getUnreadCountMap());

            return AjaxResult.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> data = new HashMap<>();
            data.put("list", getDemoMessages());
            data.put("total", 5);
            data.put("unreadCount", getUnreadCountMap());
            return AjaxResult.success(data);
        }
    }

    private Map<String, Integer> getUnreadCountMap() {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("all", 12);
        counts.put("system", 3);
        counts.put("private", 5);
        counts.put("notice", 4);
        return counts;
    }

    @PostMapping("/read")
    public AjaxResult markAsRead(@RequestBody Map<String, Long> params) {
        return AjaxResult.success();
    }

    @PostMapping("/read-all")
    public AjaxResult markAllAsRead() {
        return AjaxResult.success("已标记12条消息为已读");
    }
}
