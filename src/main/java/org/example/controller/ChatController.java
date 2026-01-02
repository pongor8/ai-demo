package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.repository.ChatHistoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.model.Media;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;

@RequiredArgsConstructor
@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatClient chatClient;
    private final ChatHistoryRepository chatHistoryRepository;

//    @RequestMapping(value = "/chat", produces = "text/html;charset=UTF-8")
//    public Flux<String> chat(String prompt,String chatId){
//        chatHistoryRepository.save("chat",chatId);
//        Flux<String> content = chatClient
//                .prompt(prompt)
//                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId))
//                .stream()
//                .content();
//        return content;
//    }

    @RequestMapping(value = "/chat", produces = "text/html;charset=utf-8")
    public Flux<String> chat(
            @RequestParam("prompt") String prompt,
            @RequestParam("chatId") String chatId,
            @RequestParam(value = "files", required = false) List<MultipartFile> files) {
        // 1.保存会话id
        chatHistoryRepository.save("chat", chatId);
        // 2.请求模型
        if (files == null || files.isEmpty()) {
            // 没有附件，纯文本聊天
            return textChat(prompt, chatId);
        } else {
            // 有附件，多模态聊天
            return multiModalChat(prompt, chatId, files);
        }

    }

    private Flux<String> multiModalChat(String prompt, String chatId, List<MultipartFile> files) {
        List<Media> mediaList = files.stream().map(f -> {
            return new Media(MimeType.valueOf(Objects.requireNonNull(f.getContentType())), f.getResource());
        }).toList();
//        List<Media> mediaList1 = new ArrayList<>();
//        for (MultipartFile file : files) {
//            Media media1 = new Media(MimeType.valueOf(Objects.requireNonNull(file.getContentType())), file.getResource());
//            mediaList1.add(media1);
//        }
        Flux<String> content = chatClient
                .prompt()
                .user(t->t.text(prompt).media(mediaList.toArray(Media[]::new)))
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId))
                .stream()
                .content();
        return content;
    }

    private Flux<String> textChat(String prompt, String chatId) {
        Flux<String> content = chatClient
                .prompt(prompt)
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId))
                .stream()
                .content();
        return content;
    }
}
