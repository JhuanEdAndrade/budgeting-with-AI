package andrades.budgeting.googleGenAiTests;

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeTypeUtils;

import java.io.FileNotFoundException;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
public class GoogleGenAiTranscriptionModelIT {

    @Autowired
    GoogleGenAiChatModel chatModel;

    @ParameterizedTest
    @CsvSource({
            "recording-1.m4a, 80 reais",
            "recording-2.m4a, 1300 reais",
    })
    public void should_containExpectedKeywords_when_audioFilesAreProcessed(String fileName, String expectedKeywords) throws FileNotFoundException {

        var recording = new ClassPathResource("audio/" + fileName);
        var mimeType = MimeTypeUtils.parseMimeType("audio/mp4");
        var media = new Media(mimeType, recording);


        var userMessage = UserMessage.builder()
                .text("Transcreva exatamente o que está sendo dito neste áudio. Apenas a transcrição, sem introduções." +
                        " Caso contenha menções a valores, não transcreva como valor monetário, transcreva-o assim como o falado, por exemplo: 50 reais.")
                .media(media)
                .build();

        var response = Objects.requireNonNull(chatModel.call(new Prompt(userMessage)).getResult()).getOutput().getText();

        assertThat(response).containsIgnoringCase(expectedKeywords);

        System.out.println("Transcrição: " + response);
    }
}