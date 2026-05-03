package spring.ai.example.spring_ai_demo;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import spring.ai.example.spring_ai_demo.tools.ShareRepository;
import spring.ai.example.spring_ai_demo.tools.ShareTools;
import spring.ai.example.spring_ai_demo.tools.stock.StockTools;

@SpringBootApplication
public class SpringAiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiDemoApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public StockTools stockTools() {
        return new StockTools(restTemplate());
    }

    @Bean
    public ShareTools walletTools(ShareRepository shareRepository) {
        return new ShareTools(shareRepository);
    }

//    @Bean
//    public EmbeddingModel embeddingModel() {
//        // Can be any other EmbeddingModel implementation.
//        return new OpenAiEmbeddingModel(OpenAiApi.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
//    }
}
