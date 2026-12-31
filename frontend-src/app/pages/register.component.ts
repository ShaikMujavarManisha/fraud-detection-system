import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-register', standalone: true, imports: [FormsModule, CommonModule, RouterLink],
  template: `
  <div class="card narrow"><h2>Customer registration</h2>
    <input placeholder="Full name" [(ngModel)]="f.name"><input placeholder="Email" [(ngModel)]="f.email">
    <input type="password" placeholder="Password (6+ chars)" [(ngModel)]="f.password">
    <input placeholder="Home city (e.g. Hyderabad)" [(ngModel)]="f.homeCity">
    <button (click)="go()">Create account</button><p class="err">{{msg}}</p>
    <p>Have an account? <a routerLink="/login">Login</a></p></div>`
})
export class RegisterComponent {
  f = { name: '', email: '', password: '', homeCity: 'Hyderabad' }; msg = '';
  constructor(private api: ApiService) {}
  go() { this.api.register(this.f).subscribe({ next: r => this.api.saveSession(r), error: e => this.msg = this.api.err(e) }); }
}
