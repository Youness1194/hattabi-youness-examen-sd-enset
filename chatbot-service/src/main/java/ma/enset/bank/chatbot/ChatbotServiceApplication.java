package ma.enset.bank.chatbot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ChatbotServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChatbotServiceApplication.class, args);
	}

	@Bean
	ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
		return builder
				.defaultSystem(
						"""
								Tu es l'assistant conversationnel d'une banque. Réponds en français, de façon brève.
								Pour toute question sur les bénéficiaires ou les virements, utilise OBLIGATOIREMENT les outils disponibles.
								N'invente jamais de données. Si un outil ne renvoie rien, dis-le.
								Tu es en lecture seule : tu ne peux ni créer, ni modifier, ni annuler un bénéficiaire ou un virement.""")
				.defaultToolCallbacks(mcpTools)
				.build();
	}
}
