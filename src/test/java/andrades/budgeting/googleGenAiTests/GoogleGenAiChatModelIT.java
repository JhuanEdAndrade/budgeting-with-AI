package andrades.budgeting.googleGenAiTests;

import com.google.genai.Client;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
public class GoogleGenAiChatModelIT {



    @Test
    void should_receiveResponse_when_chatModelIsCalled(){

        var options = GoogleGenAiChatOptions.builder()
                .model(GoogleGenAiChatModel.ChatModel.GEMINI_3_1_FLASH_LITE)
                .temperature(0.8)
                .responseMimeType("text/plain")
                .build();

        var chatModel = GoogleGenAiChatModel.builder()
                .genAiClient(Client.builder()
                        .apiKey(System.getenv("GEMINI_API_KEY"))
                        .build())
                .options(options)
                .build();

        var response = chatModel.call("Gere um registro de budgeting, com descrição de gasto, valor em reais e local");

        assertThat(response).isNotEmpty();
        System.out.println("Response: " + response);
    }
}
