import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root', standalone: true, imports: [RouterOutlet, CommonModule],
  template: `
  <header><b>FraudGuard</b><span *ngIf="api.token"><span class="muted">{{api.name}} ({{api.role}})</span>
    <button class="sec" (click)="api.logout()">Logout</button></span></header>
  <main><router-outlet></router-outlet></main>`
})
export class AppComponent { constructor(public api: ApiService) {} }
