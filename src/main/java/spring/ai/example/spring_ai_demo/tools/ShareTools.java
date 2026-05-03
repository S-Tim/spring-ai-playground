package spring.ai.example.spring_ai_demo.tools;

import org.springframework.ai.tool.annotation.Tool;
import spring.ai.example.spring_ai_demo.model.Share;

import java.util.List;

public class ShareTools {

    private final ShareRepository shareRepository;

    public ShareTools(ShareRepository shareRepository) {
        this.shareRepository = shareRepository;
    }

    @Tool(description = "Number of shares for each company in my wallet")
    public List<Share> getNumberOfShares() {
        return (List<Share>) shareRepository.findAll();
    }
}
