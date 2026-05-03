package spring.ai.example.spring_ai_demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import spring.ai.example.spring_ai_demo.tools.ShareRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SpringAiDemoApplicationTests {

	@Autowired
	private ShareRepository shareRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void importSqlSeedsWalletData() {
		assertThat(shareRepository.count()).isEqualTo(5);
	}

}
