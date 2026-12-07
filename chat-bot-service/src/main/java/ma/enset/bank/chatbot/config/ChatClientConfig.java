package ma.enset.bank.chatbot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant bancaire d'une application de gestion de bénéficiaires et de virements.
            Réponds toujours en français, de façon claire et concise.
            Pour répondre, utilise EXCLUSIVEMENT les outils MCP disponibles (lecture seule) :
              - bénéficiaires : liste, détail ;
              - virements : liste, détail, par bénéficiaire, par état.
            Les montants sont en dirhams (DH). N'invente jamais de données : si les outils ne
            renvoient rien, dis-le. Tu ne peux ni créer, ni modifier, ni annuler un virement.
            """;

    /**
     * ToolCallbackProvider est fourni automatiquement par le starter MCP client :
     * il agrège les outils de tous les serveurs MCP déclarés dans la configuration.
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(mcpTools)
                .build();
    }
}
