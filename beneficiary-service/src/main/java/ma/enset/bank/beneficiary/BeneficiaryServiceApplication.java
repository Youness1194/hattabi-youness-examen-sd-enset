package ma.enset.bank.beneficiary;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BeneficiaryServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(BeneficiaryServiceApplication.class, args);
	}

	@Bean
	ToolCallbackProvider beneficiaryMcpTools(BeneficiaryTools tools) {
		return MethodToolCallbackProvider.builder().toolObjects(tools).build();
	}
}