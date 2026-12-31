import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-login', standalone: true, imports: [FormsModule, CommonModule, RouterLink],
  template: `
  <div class="card narrow"><h2>Login</h2>
    <input placeholder="Email" [(ngModel)]="f.email"><input type="password" placeholder="Password" [(ngModel)]="f.password" (keyup.enter)="go()">
    <button (click)="go()">Login</button><p class="err">{{msg}}</p>
    <p>New customer? <a routerLink="/register">Register</a></p></div>`
})
export class LoginComponent {
  f = { email: '', password: '' }; msg = '';
  constructor(private api: ApiService) {}
  go() { this.api.login(this.f).subscribe({ next: r => this.api.saveSession(r), error: e => this.msg = this.api.err(e) }); }
}
