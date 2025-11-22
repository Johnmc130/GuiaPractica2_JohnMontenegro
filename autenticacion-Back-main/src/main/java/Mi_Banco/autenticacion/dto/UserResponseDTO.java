package Mi_Banco.autenticacion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private Long id;
    private String username;
    private String nombre;
    private String apellido;
    private String cedula;
    private double monto;
    private List<String> questions;
    private List<String> icons;
    private int randomQuestionIndex;
    private String assignedIcon;
}
