package spring.ai.example.spring_ai_demo.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import spring.ai.example.spring_ai_demo.tools.stock.StockTools;
import spring.ai.example.spring_ai_demo.tools.ShareTools;

import java.util.Map;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final ChatClient chatClient;
    private final StockTools stockTools;
    private final ShareTools shareTools;

    public WalletController(ChatClient.Builder chatClientBuilder, StockTools stockTools, ShareTools shareTools) {
        this.chatClient = chatClientBuilder.defaultAdvisors(new SimpleLoggerAdvisor()).build();
        this.stockTools = stockTools;
        this.shareTools = shareTools;
    }

    @GetMapping
    String calculateWalletValue() {
        PromptTemplate pt = new PromptTemplate("""
                What’s the current value in dollars of my wallet based on the latest stock daily prices ?
                """);

        return this.chatClient.prompt(pt.create()).tools(stockTools, shareTools).call().content();
    }

    @GetMapping("/highest-day/{days}")
    String calculateHighestWalletValue(@PathVariable int days) {
        PromptTemplate pt = new PromptTemplate("""
                On which day during last {days} days my wallet had the highest value in dollars based on the historical daily stock prices ?
                """);

        return this.chatClient.prompt(pt.create(Map.of("days", days))).tools(stockTools, shareTools).call().content();
    }
}
