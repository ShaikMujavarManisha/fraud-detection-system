import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ApiService } from '../api.service';
import { MonitorComponent } from './monitor.component';

@Component({
  selector: 'app-admin', standalone: true, imports: [CommonModule, FormsModule, MonitorComponent],
  template: `
  <div class="card"><h3>Dashboard</h3>
    <div class="row"><span class="stat" *ngFor="let k of tiles"><b>{{stats[k[0]]}}</b><br>{{k[1]}}</span></div>
    <p class="muted" *ngIf="stats.byCategory">By category:
      <span class="chip" *ngFor="let c of keys(stats.byCategory)">{{c}}: {{stats.byCategory[c]}}</span></p></div>

  <div class="card"><h3>High-risk transactions</h3>
    <p class="muted" *ngIf="!high.length">None.</p>
    <div *ngFor="let h of high" class="job">#{{h.transaction.id}} · ₹{{h.transaction.amount}} · {{h.transaction.location}} ·
      <span class="chip bad">{{h.assessment.riskLevel}} {{h.assessment.finalScore}}</span> <span class="muted">{{h.assessment.reasons}}</span></div></div>

  <app-monitor></app-monitor>

  <div class="card"><h3>All transactions</h3>
    <div class="row"><select [(ngModel)]="flt.fraudStatus" (change)="loadTxns()"><option value="">All</option><option>NORMAL</option><option>FLAGGED</option></select>
      <input type="number" placeholder="Min amount" [(ngModel)]="flt.minAmount"><button (click)="loadTxns()">Filter</button></div>
    <table><tr><th>ID</th><th>Customer</th><th>Date</th><th>Amount</th><th>Location</th><th>Txn</th><th>Fraud check</th></tr>
      <tr *ngFor="let x of txns"><td>{{x.id}}</td><td>{{x.account.user.name}}</td><td>{{x.createdAt | date:'short'}}</td><td>₹{{x.amount}}</td><td>{{x.location}}</td><td>{{x.status}}</td>
        <td><span class="chip" [class.bad]="x.fraudStatus==='FLAGGED'">{{x.fraudStatus}}</span></td></tr></table></div>

  <div class="card"><h3>Create staff account</h3>
    <div class="row"><input placeholder="Name" [(ngModel)]="u.name"><input placeholder="Email" [(ngModel)]="u.email"><input type="password" placeholder="Password" [(ngModel)]="u.password">
      <select [(ngModel)]="u.role"><option>ANALYST</option><option>ADMIN</option></select><button (click)="createUser()">Create</button></div>
    <p class="ok">{{msg}}</p><p class="err">{{err}}</p>
    <div *ngFor="let x of users" class="row"><span>{{x.name}} · {{x.email}}</span><span class="chip">{{x.role}}</span></div></div>

  <div class="card"><h3>Audit log</h3>
    <div *ngFor="let l of logs" class="row muted"><span>{{l.createdAt | date:'short'}}</span><span>{{l.actor}}</span><span><b>{{l.action}}</b></span><span>{{l.details}}</span></div></div>`
})
export class AdminComponent implements OnInit {
  tiles = [['totalTransactions', 'Total'], ['normal', 'Normal'], ['flagged', 'Flagged'], ['highRisk', 'High risk'], ['openAlerts', 'Open alerts'], ['underReview', 'Under review'], ['confirmedFraud', 'Confirmed fraud'], ['falsePositives', 'False positives']];
  stats: any = {}; high: any[] = []; txns: any[] = []; users: any[] = []; logs: any[] = []; msg = ''; err = '';
  flt: any = { fraudStatus: '', minAmount: '' }; u: any = { name: '', email: '', password: '', role: 'ANALYST' };
  constructor(private api: ApiService) {}
  keys(o: any) { return Object.keys(o || {}); }
  ngOnInit() {
    this.api.get('/fraud/stats').subscribe(s => this.stats = s); this.api.get('/fraud/high-risk').subscribe(h => this.high = h);
    this.loadTxns(); this.loadUsers(); this.api.get('/admin/audit-logs').subscribe(l => this.logs = l);
  }
  loadTxns() { this.api.get('/transactions', this.flt).subscribe(t => this.txns = t); }
  loadUsers() { this.api.get('/admin/users').subscribe(x => this.users = x); }
  createUser() {
    this.msg = ''; this.err = '';
    this.api.post('/admin/users', this.u).subscribe({ next: () => { this.msg = 'Account created'; this.loadUsers(); }, error: e => this.err = this.api.err(e) });
  }
}
