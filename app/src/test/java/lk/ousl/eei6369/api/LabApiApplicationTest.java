package lk.ousl.eei6369.api;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class LabApiApplicationTest {
    @Test
    void mainDelegatesToSpringApplication() {
        String[] args = {"--spring.main.banner-mode=off"};

        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            LabApiApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(LabApiApplication.class, args));
        }
    }
}
