package Mi_Banco.autenticacion.service;

import Mi_Banco.autenticacion.dto.UserResponseDTO;
import Mi_Banco.autenticacion.model.ChallengeRequest;
import Mi_Banco.autenticacion.model.LoginRequest;
import Mi_Banco.autenticacion.model.User;
import Mi_Banco.autenticacion.repository.UserRepository;
import Mi_Banco.autenticacion.security.AESUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class UserService {

	private static final Logger logger = LoggerFactory.getLogger(UserService.class);

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public UserResponseDTO login(LoginRequest request) {
		User user = userRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

		// Verificar contraseña con BCrypt
		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			logger.warn("Intento de login fallido para usuario: {}", request.getUsername());
			throw new RuntimeException("Credenciales inválidas");
		}

		logger.info("Login exitoso para usuario: {}", request.getUsername());
		return convertToDTO(user, -1);
	}

	public UserResponseDTO getChallenge(Long userId) {
		if (userId == null) {
			throw new RuntimeException("ID de usuario no puede ser null");
		}
		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		List<String> questions = user.getQuestions();
		if (questions == null || questions.isEmpty()) {
			logger.error("Usuario sin preguntas de seguridad: {}", userId);
			throw new RuntimeException("Usuario sin preguntas de seguridad configuradas");
		}

		Random rand = new Random();
		int randomIndex = rand.nextInt(questions.size());

		logger.info("Desafío generado para usuario ID: {}, pregunta índice: {}", userId, randomIndex);
		return convertToDTO(user, randomIndex);
	}

	public boolean verifyChallenge(Long userId, ChallengeRequest request) {
		if (userId == null) {
			throw new RuntimeException("ID de usuario no puede ser null");
		}
		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		List<String> encryptedAnswers = user.getAnswers();

		if (request.getQuestionIndex() < 0 || request.getQuestionIndex() >= encryptedAnswers.size()) {
			logger.warn("Índice de pregunta inválido para usuario ID: {}", userId);
			return false;
		}

		try {
			String decryptedAnswer = AESUtil.decrypt(encryptedAnswers.get(request.getQuestionIndex()));

			if (!decryptedAnswer.equalsIgnoreCase(request.getAnswer().trim())) {
				logger.warn("Respuesta de desafío incorrecta para usuario ID: {}", userId);
				return false;
			}

			if (!user.getAssignedIcon().equals(request.getIcon())) {
				logger.warn("Icono incorrecto para usuario ID: {}", userId);
				return false;
			}

			logger.info("Desafío verificado exitosamente para usuario ID: {}", userId);
			return true;

		} catch (Exception e) {
			logger.error("Error al verificar desafío para usuario ID: {}", userId, e);
			return false;
		}
	}

	public UserResponseDTO getAccount(Long userId) {
		if (userId == null) {
			throw new RuntimeException("ID de usuario no puede ser null");
		}
		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
		return convertToDTO(user, -1);
	}

	private UserResponseDTO convertToDTO(User user, int randomQuestionIndex) {
		return UserResponseDTO.builder().id(user.getId()).username(user.getUsername()).nombre(user.getNombre())
				.apellido(user.getApellido()).cedula(user.getCedula()).monto(user.getMonto())
				.questions(user.getQuestions()).icons(user.getIcons()).randomQuestionIndex(randomQuestionIndex)
				.assignedIcon(user.getAssignedIcon()).build();
	}
}