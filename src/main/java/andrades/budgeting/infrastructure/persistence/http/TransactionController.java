package andrades.budgeting.infrastructure.persistence.http;


import andrades.budgeting.application.ListTransactionsByCategoryUseCase;
import andrades.budgeting.application.PersistTransactionUseCase;
import andrades.budgeting.application.services.GoogleSpeechService;
import andrades.budgeting.domain.Category;
import andrades.budgeting.infrastructure.persistence.http.request.TransactionRequest;
import andrades.budgeting.infrastructure.persistence.http.response.TransactionResponse;
import com.google.common.net.HttpHeaders;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;
    private final GoogleGenAiChatModel googleGenAiChatModel;
    private final ChatClient chatClient;
    private final GoogleSpeechService googleSpeechService;


    private final Resource systemMsg;


    public TransactionController(PersistTransactionUseCase persistTransactionUseCase,
                                 ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                 GoogleGenAiChatModel googleGenAiChatModel,
                                 ChatClient.Builder chatClientBuilder,
                                 @Value("classpath:/prompts/system-message.st")Resource systemMsg,
                                 GoogleSpeechService googleSpeechService) throws IOException {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
        this.googleGenAiChatModel = googleGenAiChatModel;
        this.googleSpeechService = googleSpeechService;
        this.chatClient = chatClientBuilder
                .defaultSystem(systemMsg.getContentAsString(Charset.defaultCharset()))
                .defaultTools(persistTransactionUseCase, listTransactionsByCategoryUseCase)
                .build();
        this.systemMsg = systemMsg;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody TransactionRequest request) {
        var transaction = persistTransactionUseCase.execute(request.toInput());
        return TransactionResponse.from(transaction);
    }

    @GetMapping("/{category}")
    public List<TransactionResponse> readTransactions(@PathVariable Category category) {
        return listTransactionsByCategoryUseCase.execute(category)
                .stream()
                .map(TransactionResponse::from)
                .toList();

    }

    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public ResponseEntity<byte[]> transcribeAndProcess(@RequestParam("file") MultipartFile file) throws IOException {
        var resource = file.getResource();
        var mimeType = MimeTypeUtils.parseMimeType(Objects.requireNonNull(file.getContentType()));
        var media = new Media(mimeType, resource);

        UserMessage userMessage = UserMessage.builder()
                .text("Ouça o áudio em anexo e registre a transação relatada usando as ferramentas disponíveis.")
                .media(media)
                .build();

        assert userMessage.getText() != null;
        var request = chatClient.prompt().messages(userMessage).call().content();

        byte[] responseAudioBytes = googleSpeechService.synthesize(request);

        var response = ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resposta-assistente.mp3\"")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(responseAudioBytes);

        return response;

    }
}
