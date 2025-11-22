package Mi_Banco.autenticacion.config;

import Mi_Banco.autenticacion.model.User;
import Mi_Banco.autenticacion.model.UserQuestion;
import Mi_Banco.autenticacion.repository.UserRepository;
import Mi_Banco.autenticacion.repository.UserQuestionRepository;
import Mi_Banco.autenticacion.security.AESUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner loadData(UserRepository userRepository, 
                                      UserQuestionRepository questionRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            // Verificar si ya existen usuarios
            if (userRepository.count() > 0) {
                return; // No reinicializar datos
            }

            // Crear usuario usando Lombok builder
            User user = User.builder()
                    .username("carlos")
                    .password(passwordEncoder.encode("1234")) // Hash con BCrypt
                    .nombre("Carlos")
                    .apellido("Mendoza")
                    .cedula("0506070809")
                    .monto(500.0)
                    .assignedIcon("sol.png")
                    .icons(Arrays.asList("sol.png", "luna.png", "estrella.png"))
                    .build();

            user = userRepository.save(user);

            // Crear preguntas de seguridad usando Lombok builder
            final User savedUser = user;
            
            UserQuestion q1 = UserQuestion.builder()
                    .user(savedUser)
                    .question("¿Nombre de tu mascota?")
                    .answer(AESUtil.encrypt("Fido")) // Cifrada con AES
                    .build();

            UserQuestion q2 = UserQuestion.builder()
                    .user(savedUser)
                    .question("¿Ciudad favorita?")
                    .answer(AESUtil.encrypt("Quito")) // Cifrada con AES
                    .build();

            UserQuestion q3 = UserQuestion.builder()
                    .user(savedUser)
                    .question("¿Nombre de tu mejor amigo/a?")
                    .answer(AESUtil.encrypt("Ana")) // Cifrada con AES
                    .build();

            UserQuestion q4 = UserQuestion.builder()
                    .user(savedUser)
                    .question("¿Color favorito?")
                    .answer(AESUtil.encrypt("Azul")) // Cifrada con AES
                    .build();

            questionRepository.save(q1);
            questionRepository.save(q2);
            questionRepository.save(q3);
            questionRepository.save(q4);
        };
    }
}
