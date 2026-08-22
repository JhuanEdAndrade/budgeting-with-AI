package andrades.budgeting.application.services;

import com.google.cloud.texttospeech.v1.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GoogleSpeechService {

    @Value("${google.tts.language-code:pt-BR}")
    private String languageCode;

    @Value("${google.tts.voice-name:pt-BR-Neural2-B}")
    private String voiceName;

    @Value("${google.tts.audio-encoding:MP3}")
    private String audioEncodingString;

    public byte[] synthesize(String textToSpoken) {
        try (TextToSpeechClient textToSpeechClient = TextToSpeechClient.create()) {

            SynthesisInput input = SynthesisInput.newBuilder().setText(textToSpoken).build();

            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder()
                    .setLanguageCode(languageCode)
                    .setName(voiceName)
                    .build();

            AudioEncoding encodingEnum = AudioEncoding.valueOf(audioEncodingString.toUpperCase());
            AudioConfig audioConfig = AudioConfig.newBuilder()
                    .setAudioEncoding(encodingEnum)
                    .build();

            SynthesizeSpeechResponse response = textToSpeechClient.synthesizeSpeech(input, voice, audioConfig);
            return response.getAudioContent().toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Falha ao gerar o áudio no Google Cloud TTS", e);
        }
    }
}