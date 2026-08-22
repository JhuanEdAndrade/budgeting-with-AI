package andrades.budgeting.googleGenAiTests;

import andrades.budgeting.application.services.GoogleSpeechService;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GOOGLE_APPLICATION_CREDENTIALS", matches = ".+")
public class GoogleCloudTextToSpeechIT {

    @Autowired
    GoogleSpeechService speechService;

    @ParameterizedTest
    @CsvSource({
            "'Olá, o seu gasto de 80 reais foi registrado com sucesso.'",
            "'Atenção: transação suspeita no valor de 1300 reais identificada.'"
    })
    public void should_generateAudioBytes_when_validTextIsProvided(String textToSpeak) {


        byte[] audioBytes = speechService.synthesize(textToSpeak);


        assertThat(audioBytes).isNotNull();
        assertThat(audioBytes.length).isGreaterThan(1024);


        System.out.println("Sucesso! Áudio gerado para o texto: '" + textToSpeak + "'");
        System.out.println("Tamanho do arquivo MP3: " + audioBytes.length + " bytes.");
    }
}