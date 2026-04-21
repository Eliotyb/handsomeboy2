package com.kindergarten.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kindergarten.entity.Message;
import java.util.Map;

public interface IMessageService extends IService<Message> {

    Page<Message> selectMessagePage(Page<Message> page, String type);

    int markAsRead(Long messageId);

    int markAllAsRead(Long receiverId);

    Map<String, Integer> getUnreadCount(Long receiverId);
}
