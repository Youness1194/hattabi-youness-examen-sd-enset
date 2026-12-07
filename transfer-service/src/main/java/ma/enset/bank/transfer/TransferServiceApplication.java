package ma.enset.bank.transfer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TransferServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransferServiceApplication.class, args);
	}

	@Bean
	ToolCallbackProvider beneficiaryMcpTools(TransferTools tools) {
		return MethodToolCallbackProvider.builder().toolObjects(tools).build();
	}

}
