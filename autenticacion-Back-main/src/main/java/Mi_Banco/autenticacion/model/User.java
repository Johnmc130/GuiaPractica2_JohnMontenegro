package Mi_Banco.autenticacion.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    private String nombre;
    private String apellido;
    
    @Column(unique = true)
    private String cedula;
    
    private double monto;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<UserQuestion> questions;

    @ElementCollection
    @CollectionTable(name = "user_icons", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "icon")
    private List<String> icons;

    private String assignedIcon;

    // Método auxiliar para obtener respuestas cifradas
    public List<String> getAnswers() {
        if (questions == null || questions.isEmpty()) {
            return List.of();
        }
        return questions.stream()
                .map(UserQuestion::getAnswer)
                .collect(Collectors.toList());
    }

    // Método auxiliar para obtener las preguntas
    public List<String> getQuestions() {
        if (questions == null || questions.isEmpty()) {
            return List.of();
        }
        return questions.stream()
                .map(UserQuestion::getQuestion)
                .collect(Collectors.toList());
    }
}