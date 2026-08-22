package andrades.budgeting;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.http.MediaType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@RestController
@RequestMapping("/api")
public class TranscriptionModelController {


    GoogleGenAiChatModel googleGenAiChatModel;

    public TranscriptionModelController(GoogleGenAiChatModel googleGenAiChatModel) {
        this.googleGenAiChatModel = googleGenAiChatModel;
    }

    @PostMapping(value = "/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String transcribe(@RequestParam("file") MultipartFile file) {
        var resource = file.getResource();
        var mimeType = MimeTypeUtils.parseMimeType(Objects.requireNonNull(file.getContentType()));
        var media = new Media(mimeType, resource);

        UserMessage userMessage = UserMessage.builder()
                .text("Transcreva o áudio original sem perda de conteúdo. Exatamente como é falado.")
                .media(media)
                .build();

        return Objects.requireNonNull(googleGenAiChatModel.call(new Prompt(userMessage)).getResult()).getOutput().getText();

    }

}
