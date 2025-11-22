import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { LoadingService } from '../services/loading.service';
import { User } from '../models/auth.models';

@Component({
  standalone: true,
  selector: 'app-challenge',
  templateUrl: './challenge.component.html',
  styleUrls: ['./challenge.component.css'],
  imports: [
    CommonModule,
    ReactiveFormsModule
  ]
})
export class ChallengeComponent implements OnInit {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  public loadingService = inject(LoadingService);

  currentQuestion = signal<string>('');
  questionIndex = signal<number>(0);
  icons = computed(() => this.auth.challengeData()?.icons || []);
  selectedIcon = signal<string>('');
  errorMessage = signal<string>('');
  userId = signal<number>(0);

  // Lista de iconos profesionales
  iconsList = signal([
    { type: 'sol', name: 'Sol', value: 'sol.png' },
    { type: 'luna', name: 'Luna', value: 'luna.png' },
    { type: 'estrella', name: 'Estrella', value: 'estrella.png' }
  ]);

  challengeForm = this.fb.group({
    answer: ['', [Validators.required, Validators.minLength(2)]]
  });

  get answer() { return this.challengeForm.get('answer'); }

  ngOnInit(): void {
    const userId = this.auth.getUserId();
    if (!userId) {
      this.router.navigate(['/login']);
      return;
    }
    this.userId.set(userId);
    this.loadChallenge();
  }

  loadChallenge() {
    this.auth.getChallenge(this.userId()).subscribe({
      next: (user: User) => {
        this.currentQuestion.set(user.questions[user.randomQuestionIndex]);
        this.questionIndex.set(user.randomQuestionIndex);
        this.selectedIcon.set('');
        this.challengeForm.reset();
        this.errorMessage.set('');
      },
      error: (err: Error) => {
        this.errorMessage.set('Error al cargar el desafío');
        console.error(err);
      }
    });
  }

  selectIcon(icon: string) {
    this.selectedIcon.set(icon);
    this.errorMessage.set('');
  }

  verify() {
    if (this.challengeForm.invalid) {
      this.errorMessage.set('Por favor responde la pregunta');
      return;
    }

    if (!this.selectedIcon()) {
      this.errorMessage.set('Por favor selecciona un ícono');
      return;
    }

    const request = {
      answer: this.challengeForm.value.answer!,
      icon: this.selectedIcon(),
      questionIndex: this.questionIndex()
    };

    this.auth.verifyChallenge(this.userId(), request).subscribe({
      next: (response) => {
        if (response.valid) {
          this.router.navigate(['/account']);
        } else {
          this.errorMessage.set('Respuesta incorrecta o ícono equivocado');
          this.challengeForm.get('answer')?.reset();
          this.selectedIcon.set('');
        }
      },
      error: (err: Error) => {
        this.errorMessage.set(err.message || 'Error al verificar');
      }
    });
  }

  cambiarPregunta() {
    this.loadChallenge();
  }
}
