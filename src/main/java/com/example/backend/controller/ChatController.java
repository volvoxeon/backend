package com.example.backend.controller; // 👈 这一行非常重要，必须对应你的文件夹路径

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    // 模拟数据库/Redis，用于暂存还未被安卓端取走的消息
    public static final Map<String, List<Map<String, String>>> messageStore = new ConcurrentHashMap<>();

    // === 1. 发送接口 (Android -> RocketMQ) ===
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, String> payload) {
        String sender = payload.get("sender");
        String receiver = payload.get("receiver");
        String content = payload.get("content");

        if (sender == null || receiver == null || content == null) {
            return ResponseEntity.badRequest().body("缺少参数");
        }

        Map<String, String> message = new HashMap<>();
        message.put("sender", sender);
        message.put("receiver", receiver);
        message.put("content", content);
        message.put("timestamp", String.valueOf(System.currentTimeMillis()));

        // 发送到 RocketMQ 的 "chat-topic" 主题
        rocketMQTemplate.sendOneWay("chat-topic", message);

        return ResponseEntity.ok(Map.of("status", "success", "msg", "已发送至MQ"));
    }

    // === 2. 拉取接口 (Android <- Server Memory) ===
    @GetMapping("/poll/{username}")
    public ResponseEntity<?> pollMessages(@PathVariable String username) {
        List<Map<String, String>> messages = messageStore.get(username);

        if (messages == null || messages.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        List<Map<String, String>> result = new ArrayList<>(messages);
        messageStore.remove(username);

        return ResponseEntity.ok(result);
    }
}

// === 3. RocketMQ 消费者 (MQ -> Server Memory) ===
@Service
@RocketMQMessageListener(topic = "chat-topic", consumerGroup = "chat-consumer-group")
class ChatConsumer implements RocketMQListener<Map<String, String>> {

    @Override
    public void onMessage(Map<String, String> message) {
        String receiver = message.get("receiver");
        System.out.println(">>> RocketMQ 收到消息，发给: " + receiver);

        ChatController.messageStore.computeIfAbsent(receiver, k -> new ArrayList<>());
        ChatController.messageStore.get(receiver).add(message);
    }
}
