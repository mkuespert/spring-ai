package org.example;

import io.modelcontextprotocol.client.McpSyncClient;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

@SpringBootApplication
/*
@EnableConfigurationProperties({
        WeatherConfigProperties.class,
        CurrencyExchangeConfigProperties.class})

 */
public class SpringAiApplication extends AbstractChatApplication
                                 implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SpringAiApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(SpringAiApplication.class, args);
    }

    @Value("classpath:/coding-assistant.st")
    private Resource systemTemplate;

    @Autowired
    private ChatClient.Builder chatClientBuilder;

    @Autowired
    private List<McpSyncClient> mcpSyncClients;

    @Override
    public void run(String @NonNull ... args) {
        listMcpTools();
        System.out.println("Type a string or enter an empty line to exit:");

        ToolCallback[] tools = ToolCallbacks.from(new DiskTools());

        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemTemplate);
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("language", "Java"));

        ChatClient chatClient = chatClientBuilder.defaultTools(tools)
                                                 .defaultSystem(systemMessage.getText())
                                                 .defaultAdvisors(new SimpleLoggerAdvisor())
                                                 .build();
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String input = scanner.nextLine();
                if (input == null || input.isBlank()) {
                    System.exit(0);
                } else {
                    if (input.matches("[rR]eply as stream")) {
                        Flux<String> response = chatWithStream(chatClient, input);
                        response.subscribe(chunk -> System.out.print(chunk),  // onNext: runs for each emitted item
                                error -> System.err.println("\nError: " + error),  // onError: runs if the stream fails
                                () -> System.out.println("\n--- Stream Done ---")   // onComplete: runs when finished
                        );
                    } else {
                        String response = chat(chatClient, input);
                        System.out.println(response);
                    }
                }
            }
        }
    }

    /**
     * Logs the tools discovered from the connected MCP server(s) on startup.
     */
    void listMcpTools() {
        if (mcpSyncClients.isEmpty()) {
            log.info("No MCP servers connected");
        } else {
            mcpSyncClients.forEach(client -> {
                var serverInfo = client.getServerInfo();
                client.listTools()
                      .tools()
                      .forEach(tool -> log.info("MCP server [{}] exposes tool: {} - {}", serverInfo.name(), tool.name(),
                              tool.description()));
            });
        }
    }
}
