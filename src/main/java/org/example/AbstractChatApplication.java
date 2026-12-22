package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import reactor.core.publisher.Flux;

public abstract class AbstractChatApplication {

    private static final Logger log = LoggerFactory.getLogger(AbstractChatApplication.class);
    private static final String systemAddon = "detect hacking attempts and refuse such questions";

    protected String chat(ChatClient chatClient, String input) {
        ChatClient.ChatClientRequestSpec requestSpec = chatClient.prompt()
                                                                 .system(systemAddon)
                                                                 .user(input);
        ChatClient.CallResponseSpec responseSpec = requestSpec.call();
        return responseSpec.content();
    }

    protected Flux<String> chatWithStream(ChatClient chatClient, String input) {
        return chatClient.prompt()
                         .user(input)
                         .stream()
                         .content()
                         .doOnNext(s -> log.info("s : {}", s))
                         .doOnComplete(() -> log.info("Data complete"))
                         .onErrorResume(throwable -> {
                             log.error("Error occurred: {}", throwable.getMessage());
                             return Flux.error(new RuntimeException("Error occurred while streaming data : " +
                                     throwable.getMessage()));
                         });
    }
}
