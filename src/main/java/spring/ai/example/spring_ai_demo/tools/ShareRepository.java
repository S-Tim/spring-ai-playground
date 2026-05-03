package spring.ai.example.spring_ai_demo.tools;


import org.springframework.data.repository.CrudRepository;
import spring.ai.example.spring_ai_demo.model.Share;

public interface ShareRepository extends CrudRepository<Share, Long> {
}
