export interface User {
  id: number;
  username: string;
  nombre: string;
  apellido: string;
  cedula: string;
  monto: number;
  questions: string[];
  icons: string[];
  randomQuestionIndex: number;
  assignedIcon: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface ChallengeRequest {
  answer: string;
  icon: string;
  questionIndex: number;
}

export interface ChallengeResponse {
  valid: boolean;
}

export interface ErrorResponse {
  timestamp: string;
  message: string;
  status: number;
}
