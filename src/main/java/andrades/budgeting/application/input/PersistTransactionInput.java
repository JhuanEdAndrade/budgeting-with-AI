package andrades.budgeting.application.input;

import andrades.budgeting.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.ai.tool.annotation.ToolParam;

public record PersistTransactionInput(@ToolParam(description ="Descrição do gasto" )
                                      @NotBlank(message = "A descrição não pode estar em branco.")
                                      @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")String description,
                                      @ToolParam(description ="Valor do gasto (em centavos). Exemplo: R$85,70" )
                                      @NotNull(message = "O valor da transação é obrigatório.")
                                      @Positive(message = "O valor deve ser maior que zero.")long amount,
                                      @ToolParam(description ="Categoria de uma transação" + "A categoria exata do gasto. " +
                                              "Use GROCERIES para mercado e comida. " +
                                              "Use BEAUTY para cosméticos e salão. " +
                                              "Use PHARMA para remédios e saúde. " +
                                              "Use FURNITURE para móveis e casa. " +
                                              "Use AUTO para combustível, peças de carro e manutenção." )
                                      @NotNull(message = "A categoria é obrigatória.")Category category) {
}
