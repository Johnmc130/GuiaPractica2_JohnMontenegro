package Mi_Banco.autenticacion.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class ChallengeRequest {
    @NotBlank(message = "La respuesta es requerida")
    private String answer;
    
    @NotBlank(message = "El icono es requerido")
    private String icon;
    
    @NotNull(message = "El índice de pregunta es requerido")
    @PositiveOrZero(message = "El índice debe ser positivo o cero")
    private int questionIndex;
}