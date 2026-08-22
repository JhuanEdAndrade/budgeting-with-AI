package andrades.budgeting;


import andrades.budgeting.application.services.GoogleSpeechService;
import com.google.common.net.HttpHeaders;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@RestController
@RequestMapping("/api")
public class TextToSpeechController {

    GoogleSpeechService googleSpeechService;
    GoogleGenAiChatModel googleGenAiChatModel;

    public TextToSpeechController(GoogleSpeechService googleSpeechService, GoogleGenAiChatModel googleGenAiChatModel) {
        this.googleSpeechService = googleSpeechService;
        this.googleGenAiChatModel = googleGenAiChatModel;
    }

    @PostMapping(value = "/processVoiceCommand", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<byte[]> processVoiceCommand(@RequestParam("file") MultipartFile file) {
        String contentType = file.getContentType();

        var media = new Media(Objects.requireNonNull(MimeTypeUtils.parseMimeType(contentType)), file.getResource());

        UserMessage userMessage = UserMessage.builder()
                .text("Aja como um assistente financeiro pessoal muito simpático. Ouça o gasto relatado no áudio " +
                        "e responda de forma curta e natural (máximo de 2 frases) confirmando que o valor e a categoria foram registrados.")
                .media(media)
                .build();

        String assistentTextReply = Objects.requireNonNull(googleGenAiChatModel.call(new Prompt(userMessage))
                        .getResult())
                .getOutput()
                .getText();

        System.out.println("O Gemini respondeu " + assistentTextReply);

        byte[] responseAudioBytes = googleSpeechService.synthesize(assistentTextReply);

        var response = ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resposta-assistente.mp3\"")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(responseAudioBytes);

        return response;
    }

}
