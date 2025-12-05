package batch.demo4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class Demo4Application {
    // Sẽ lỗi ở dòng 23  và roll back 21 22  vì chunk 10
    public static void main(String[] args) {
        SpringApplication.run(Demo4Application.class, args);
    }

}
