package ma.enset.bank.chatbot;

import java.util.Arrays;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {
    public record Ask(String message) {
    }

    public record Answer(String reply) {
    }

    private final ChatClient chat;
    private final ToolCallbackProvider tools;

    public ChatController(ChatClient chat, ToolCallbackProvider tools) {
        this.chat = chat;
        this.tools = tools;
    }

    @PostMapping
    public Answer ask(@RequestBody Ask a) {
        return new Answer(chat.prompt().user(a.message()).call().content());
    }

    @GetMapping("/tools")
    public List<String> tools() {
        return Arrays.stream(tools.getToolCallbacks()).map(t -> t.getToolDefinition().name()).toList();
    }
}