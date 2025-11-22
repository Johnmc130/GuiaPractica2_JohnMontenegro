import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { LoadingService } from '../services/loading.service';
import { User } from '../models/auth.models';

@Component({
  standalone: true,
  selector: 'app-account',
  templateUrl: './account.component.html',
  styleUrls: ['./account.component.css'],
  imports: [CommonModule]
})
export class AccountComponent implements OnInit {
  private auth = inject(AuthService);
  private router = inject(Router);
  public loadingService = inject(LoadingService);

  user = signal<User | null>(null);
  errorMessage = signal<string>('');

  formattedMonto = computed(() => {
    const monto = this.user()?.monto ?? 0;
    return new Intl.NumberFormat('es-EC', {
      style: 'currency',
      currency: 'USD'
    }).format(monto);
  });

  ngOnInit(): void {
    const userId = this.auth.getUserId();
    if (!userId) {
      this.router.navigate(['/login']);
      return;
    }

    this.loadAccount(userId);
  }

  loadAccount(userId: number) {
    this.auth.getAccount(userId).subscribe({
      next: (data: User) => {
        this.user.set(data);
      },
      error: (err: Error) => {
        this.errorMessage.set('Error al cargar la cuenta');
        console.error(err);
      }
    });
  }

  logout() {
    this.auth.logout();
    // Redirect to home page after logout
    this.router.navigateByUrl('/');
  }
}
