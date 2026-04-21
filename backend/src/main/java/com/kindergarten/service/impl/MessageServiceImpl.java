package com.kindergarten.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kindergarten.entity.Message;
import com.kindergarten.mapper.MessageMapper;
import com.kindergarten.service.IMessageService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

    @Override
    public Page<Message> selectMessagePage(Page<Message> page, String type) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();

        if (type != null && !"all".equals(type)) {
            wrapper.eq(Message::getType, type);
        }

        wrapper.orderByDesc(Message::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public int markAsRead(Long messageId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getId, messageId)
               .set(Message::getIsRead, true)
               .set(Message::getReadTime, java.time.LocalDateTime.now());
        return this.update(wrapper) ? 1 : 0;
    }

    @Override
    public int markAllAsRead(Long receiverId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getReceiverId, receiverId)
               .eq(Message::getIsRead, false)
               .set(Message::getIsRead, true)
               .set(Message::getReadTime, java.time.LocalDateTime.now());
        return this.update(wrapper) ? Math.toIntExact(this.count(new LambdaQueryWrapper<Message>().eq(Message::getReceiverId, receiverId).eq(Message::getIsRead, false))) : 0;
    }

    @Override
    public Map<String, Integer> getUnreadCount(Long receiverId) {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("all", Math.toIntExact(this.count(new LambdaQueryWrapper<Message>().eq(Message::getReceiverId, receiverId).eq(Message::getIsRead, false))));
        counts.put("system", Math.toIntExact(this.count(new LambdaQueryWrapper<Message>().eq(Message::getReceiverId, receiverId).eq(Message::getType, "system").eq(Message::getIsRead, false))));
        counts.put("private", Math.toIntExact(this.count(new LambdaQueryWrapper<Message>().eq(Message::getReceiverId, receiverId).eq(Message::getType, "private").eq(Message::getIsRead, false))));
        counts.put("notice", Math.toIntExact(this.count(new LambdaQueryWrapper<Message>().eq(Message::getReceiverId, receiverId).eq(Message::getType, "notice").eq(Message::getIsRead, false))));
        return counts;
    }
}
