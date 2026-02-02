package com.csye6225.reactive_web_service;

// import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.ConfigurableApplicationContext;
// import org.springframework.context.annotation.Bean;
// import org.springframework.security.crypto.password.PasswordEncoder;

// import com.csye6225.reactive_web_service.configuration.MyClient;

@SpringBootApplication
public class ReactiveWebServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReactiveWebServiceApplication.class, args);
		// ConfigurableApplicationContext context = SpringApplication.run(ReactiveWebServiceApplication.class, args);
		// GreetingClient greetingClient = context.getBean(GreetingClient.class);
		// System.out.println(">> Message = " + greetingClient.getMessage().block());
	}

	// @Bean
    // ApplicationRunner hashPrinter(PasswordEncoder passwordEncoder) {
    //     return args -> {
	// 		System.out.println("===========HASHED PASSWORD===========");
    //         System.out.println(passwordEncoder.encode("password123"));
	// 		System.out.println("===========HASHED PASSWORD===========");
    //         System.exit(0); // optional: auto-exit after printing
    //     };
    // }

}
