// src/app/core/services/auth.service.ts
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { ApiResponse, AuthSession } from '../models/api.models';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly SESSION_KEY = 'retailpos_session';
  private sessionSubject = new BehaviorSubject<AuthSession | null>(this.loadSession());
  session$ = this.sessionSubject.asObservable();

  constructor(private api: ApiService, private router: Router) {}

  get session(): AuthSession | null {
    return this.sessionSubject.value;
  }

  get token(): string | null {
    return this.session?.token ?? null;
  }

  get isLoggedIn(): boolean {
    return !!this.token;
  }

  login(username: string, password: string): Observable<ApiResponse<AuthSession>> {
    return this.api.call<AuthSession>('AUTH_LOGIN', { body: { username, password } }).pipe(
      tap((res) => {
        if (res.success && res.data) {
          localStorage.setItem(this.SESSION_KEY, JSON.stringify(res.data));
          this.sessionSubject.next(res.data);
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem(this.SESSION_KEY);
    this.sessionSubject.next(null);
    this.router.navigate(['/login']);
  }

  hasPermission(code: string): boolean {
    if (!code) return true;
    return this.session?.permissions?.includes(code) ?? false;
  }

  private loadSession(): AuthSession | null {
    const raw = localStorage.getItem(this.SESSION_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthSession;
    } catch {
      return null;
    }
  }
}