import { Routes } from '@angular/router';
import { roleGuard } from './api.service';
import { LoginComponent } from './pages/login.component';
import { RegisterComponent } from './pages/register.component';
import { CustomerComponent } from './pages/customer.component';
import { AnalystComponent } from './pages/analyst.component';
import { AdminComponent } from './pages/admin.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'customer', component: CustomerComponent, canActivate: [roleGuard], data: { role: 'CUSTOMER' } },
  { path: 'analyst', component: AnalystComponent, canActivate: [roleGuard], data: { role: 'ANALYST' } },
  { path: 'admin', component: AdminComponent, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  { path: '**', redirectTo: 'login' }
];
