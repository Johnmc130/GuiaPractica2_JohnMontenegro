import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { User, LoginRequest, ChallengeRequest, ChallengeResponse } from '../models/auth.models';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private apiUrl = environment.apiUrl || 'http://localhost:8080/api/auth';

  // Signals para estado reactivo
  private currentUserSignal = signal<User | null>(null);
  public currentUser = this.currentUserSignal.asReadonly();

  private challengeDataSignal = signal<{ icons: string[], assignedIcon: string } | null>(null);
  public challengeData = this.challengeDataSignal.asReadonly();

  login(credentials: LoginRequest): Observable<User> {
    return this.http.post<User>(`${this.apiUrl}/login`, credentials).pipe(
      tap(user => {
        this.currentUserSignal.set(user);
        this.setUserId(user.id);
      })
    );
  }

  getChallenge(userId: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/users/${userId}/challenge`).pipe(
      tap(user => {
        const shuffledIcons = this.shuffle([...user.icons]);
        this.challengeDataSignal.set({
          icons: shuffledIcons,
          assignedIcon: user.assignedIcon
        });
      })
    );
  }

  verifyChallenge(userId: number, request: ChallengeRequest): Observable<ChallengeResponse> {
    return this.http.post<ChallengeResponse>(
      `${this.apiUrl}/users/${userId}/verify-challenge`,
      request
    );
  }

  getAccount(userId: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/users/${userId}/account`).pipe(
      tap(user => this.currentUserSignal.set(user))
    );
  }

  logout(): void {
    this.currentUserSignal.set(null);
    this.challengeDataSignal.set(null);
    this.clearUserId();
  }

  // Helpers
  private shuffle<T>(array: T[]): T[] {
    const arr = [...array];
    for (let i = arr.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [arr[i], arr[j]] = [arr[j], arr[i]];
    }
    return arr;
  }

  getUserId(): number | null {
    const id = localStorage.getItem('userId');
    return id ? Number(id) : null;
  }

  private setUserId(id: number): void {
    localStorage.setItem('userId', id.toString());
  }

  private clearUserId(): void {
    localStorage.removeItem('userId');
  }

  isAuthenticated(): boolean {
    return this.getUserId() !== null;
  }
}
