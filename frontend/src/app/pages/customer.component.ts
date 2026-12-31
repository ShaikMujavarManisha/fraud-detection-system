import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-customer', standalone: true, imports: [FormsModule, CommonModule],
  template: `
  <div class="card" *ngIf="account"><h3>My account</h3>
    <div class="row"><span>Account: <b>{{account.accountNumber}}</b></span><span>Home city: {{account.homeCity}}</span>
      <span class="pct">Balance: ₹{{account.balance | number:'1.2-2'}}</span></div></div>

  <div class="card"><h3>New transaction</h3>
    <div class="row"><input type="number" placeholder="Amount (₹)" [(ngModel)]="t.amount">
      <select [(ngModel)]="t.category"><option *ngFor="let c of cats">{{c}}</option></select>
      <input placeholder="Location (blank = home city)" [(ngModel)]="t.location"></div>
    <label><input type="checkbox" [(ngModel)]="t.simulateFailure" style="display:inline;width:auto"> Simulate a failed attempt (for testing)</label><br>
    <button (click)="send()">Submit transaction</button> <span class="ok">{{msg}}</span><span class="err">{{err}}</span></div>

  <div class="card" *ngIf="alerts.length"><h3>Alerts</h3>
    <div *ngFor="let a of alerts" class="job">Transaction #{{a.transactionId}} (₹{{a.amount}}): {{a.message}}</div></div>

  <div class="card"><h3>Transaction history</h3>
    <div class="row"><select [(ngModel)]="flt.status" (change)="load()"><option value="">All statuses</option><option>SUCCESS</option><option>FAILED</option></select>
      <select [(ngModel)]="flt.category" (change)="load()"><option value="">All categories</option><option *ngFor="let c of cats">{{c}}</option></select></div>
    <table><tr><th>ID</th><th>Date</th><th>Amount</th><th>Category</th><th>Location</th><th>Status</th></tr>
      <tr *ngFor="let x of txns"><td>{{x.id}}</td><td>{{x.createdAt | date:'short'}}</td><td>₹{{x.amount}}</td><td>{{x.category}}</td><td>{{x.location}}</td>
        <td><span class="chip" [class.bad]="x.status==='FAILED'">{{x.status}}</span> <span class="chip warn" *ngIf="x.fraudStatus==='FLAGGED'">Under review</span></td></tr></table></div>`
})
export class CustomerComponent implements OnInit {
  cats = ['Shopping', 'Food', 'Travel', 'Bills', 'Transfer', 'Entertainment'];
  account: any; txns: any[] = []; alerts: any[] = []; msg = ''; err = '';
  t: any = { amount: null, category: 'Shopping', location: '', simulateFailure: false };
  flt: any = { status: '', category: '' };
  constructor(private api: ApiService) {}
  ngOnInit() { this.refresh(); }
  refresh() {
    this.api.get('/accounts/mine').subscribe(a => this.account = a[0]);
    this.load(); this.api.get('/transactions/alerts/mine').subscribe(a => this.alerts = a);
  }
  load() { this.api.get('/transactions', this.flt).subscribe(x => this.txns = x); }
  send() {
    this.msg = ''; this.err = '';
    this.api.post('/transactions', { ...this.t, accountId: this.account.id }).subscribe({
      next: (r: any) => { this.msg = `Transaction #${r.id} ${r.status}` + (r.fraudStatus === 'FLAGGED' ? ' - sent for security review.' : '.'); this.refresh(); },
      error: e => this.err = this.api.err(e) });
  }
}
