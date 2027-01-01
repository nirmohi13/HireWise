
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface AuthResponse {
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: string;
  message: string;
}

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
  role: string;
  companyName?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) { }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/register`,
      data
    );
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/login`,
      data
    ).pipe(
      tap(response => {
        localStorage.setItem('hirewise_token', response.token);
        localStorage.setItem('hirewise_user', JSON.stringify({
          userId: response.userId,
          fullName: response.fullName,
          email: response.email,
          role: response.role
        }));
      })
    );
  }

  getToken(): string | null {
    return localStorage.getItem('hirewise_token');
  }

  getUserRole(): string | null {
    const user = localStorage.getItem('hirewise_user');

    if (!user) {
      return null;
    }

    try {
      return JSON.parse(user).role ?? null;
    } catch {
      return null;
    }
  }

  logout(): void {
    localStorage.removeItem('hirewise_token');
    localStorage.removeItem('hirewise_user');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}
