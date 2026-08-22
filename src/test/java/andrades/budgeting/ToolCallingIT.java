package andrades.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
public class ToolCallingIT {

    @Autowired
    private GoogleGenAiChatModel googleGenAiChatModel;

    static class MathTool{

        @Tool(description = "Soma dois números inteiros, a e b")
        public int  add(int a, int b){
            return a+b;
        }

        @Tool(description = "Subtrai dois números, a e b")
        public int  subtract(int a, int b){
            return a-b;
        }
    }

    @Test
    void should_executeSum_when_prompted(){
        var chatClient = ChatClient.builder(googleGenAiChatModel)
                .defaultTools(new MathTool())
                .defaultSystem("Você é um matemático").build();

        var response = chatClient.prompt("Some 10 mais 20, depois subtraia 30 do resultado anterior. Exiba todo o cálculo até o resultado final, sem explicações.")
                .call().content();

        assertThat(response).contains("0");

        System.out.println(response);



    }

}
