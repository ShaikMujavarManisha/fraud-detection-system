import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';

const API = 'http://localhost:8081/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient, private router: Router) {}
  get token() { return localStorage.getItem('token'); }
  get role() { return localStorage.getItem('role'); }
  get name() { return localStorage.getItem('name'); }

  login(b: any) { return this.http.post<any>(`${API}/auth/login`, b); }
  register(b: any) { return this.http.post<any>(`${API}/auth/register`, b); }
  saveSession(r: any) {
    localStorage.setItem('token', r.token); localStorage.setItem('role', r.role); localStorage.setItem('name', r.name);
    this.router.navigate([r.role === 'ADMIN' ? '/admin' : r.role === 'ANALYST' ? '/analyst' : '/customer']);
  }
  logout() { localStorage.clear(); this.router.navigate(['/login']); }

  get<T = any>(p: string, params?: Record<string, any>) {
    const clean: any = {}; Object.entries(params || {}).forEach(([k, v]) => { if (v !== '' && v != null) clean[k] = v; });
    return this.http.get<T>(`${API}${p}`, { params: clean });
  }
  post<T = any>(p: string, b: any) { return this.http.post<T>(`${API}${p}`, b); }
  put<T = any>(p: string, b: any = {}) { return this.http.put<T>(`${API}${p}`, b); }
  err(e: any) { return e?.error?.message || 'Something went wrong'; }
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const t = localStorage.getItem('token');
  return next(t ? req.clone({ setHeaders: { Authorization: `Bearer ${t}` } }) : req);
};

export const roleGuard: CanActivateFn = (route) => {
  const api = inject(ApiService), router = inject(Router);
  if (api.token && api.role === route.data['role']) return true;
  router.navigate(['/login']); return false;
};
