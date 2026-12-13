package com.machine.starter.ai.registry;

import com.machine.sdk.base.context.AppAiContextHolder;
import com.machine.sdk.base.envm.ai.model.AiModelNameEnum;
import com.machine.sdk.base.exception.ai.AiBusinessException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AiChatClientRegistry {

    private final Map<AiModelNameEnum, ChatClient> clientMap = new ConcurrentHashMap<>();

    public AiChatClientRegistry(@Qualifier("deepSeekFlashChatClient") ChatClient deepSeekFlash,
                                @Qualifier("deepSeekProChatClient") ChatClient deepSeekPro,
                                @Qualifier("ollamaDefaultChatClient") ChatClient ollama,
                                @Qualifier("ollamaDeepseekR1ChatClient") ChatClient ollamaDeepseekR1,
                                @Qualifier("ollamaQwen3ChatClient") ChatClient ollamaQwen3,
                                @Qualifier("ollamaQwen3VLChatClient") ChatClient ollamaQwen3VL) {
        clientMap.put(AiModelNameEnum.DEEPSEEK_FLASH, deepSeekFlash);
        clientMap.put(AiModelNameEnum.DEEPSEEK_PRO, deepSeekPro);
        clientMap.put(AiModelNameEnum.OLLAMA_DEFAULT, ollama);
        clientMap.put(AiModelNameEnum.OLLAMA_DEEPSEEK_R1, ollamaDeepseekR1);
        clientMap.put(AiModelNameEnum.OLLAMA_QWEN3, ollamaQwen3);
        clientMap.put(AiModelNameEnum.OLLAMA_QWEN3VL, ollamaQwen3VL);
    }

    public ChatClient getClient() {
        AiModelNameEnum modelType = AppAiContextHolder.getContext().getModelType();
        if (null == modelType) {
            throw new AiBusinessException("ai.boot.starter.registry.nullModelType", "AI模型类型为空");
        }
        return clientMap.get(modelType);
    }
}
