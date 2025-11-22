package Mi_Banco.autenticacion.repository;

import Mi_Banco.autenticacion.model.UserQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserQuestionRepository extends JpaRepository<UserQuestion, Long> {
}
