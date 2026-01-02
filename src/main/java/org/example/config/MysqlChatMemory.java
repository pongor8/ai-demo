package org.example.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.domain.Conversation;
import org.example.mapper.ConversationMapper;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//@Component
@RequiredArgsConstructor
public class MysqlChatMemory implements ChatMemory {
    private final ConversationMapper conversationMapper;

    @Override
    public void add(String conversationId, List<Message> messages) {
        for(Message message:messages){
            Conversation conversation = Conversation
                    .builder()
                    .conversationId(conversationId)
                    .createTime(LocalDateTime.now())
                    .message(message.getText())
                    .type(message.getMessageType().getValue())
                    .build();
            conversationMapper.insert(conversation);
        }
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        Page<Conversation> page = new Page<>(1, lastN);
        LambdaQueryWrapper<Conversation> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Conversation::getConversationId, conversationId);
        Page<Conversation> conversationPage = conversationMapper.selectPage(page, lambdaQueryWrapper);
        List<Conversation> records = conversationPage.getRecords();
        if(records==null || records.size()==0){
            return new ArrayList<>();
        }else{
            ArrayList<Message> messages = new ArrayList<>();
            for(Conversation r: records){
                Message message = null;
                if(MessageType.USER.getValue().equals(r.getType())){
                    message = new UserMessage(r.getMessage());
                }else if(MessageType.ASSISTANT.getValue().equals(r.getType())){
                    message = new AssistantMessage(r.getMessage());
                }else if(MessageType.SYSTEM.getValue().equals(r.getType())){
                    message = new SystemMessage(r.getMessage());
                }
                messages.add(message);
            }
            return messages;
        }
    }

    @Override
    public void clear(String conversationId) {
        conversationMapper.delete(new LambdaQueryWrapper<Conversation>().eq(Conversation::getConversationId, conversationId));
    }
}
