import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ApiService } from '../api.service';

/** Shared by Admin and Fraud Analyst: alert queue, risk details, investigation notes, status updates. */
@Component({
  selector: 'app-monitor', standalone: true, imports: [FormsModule, CommonModule],
  template: `
  <div class="card"><h3>Fraud alerts</h3>
    <div class="row"><select [(ngModel)]="status" (change)="load()"><option value="">All</option>
      <option *ngFor="let s of statuses">{{s}}</option></select><button class="sec" (click)="load()">Refresh</button></div>
    <p class="muted" *ngIf="!alerts.length">No alerts.</p>
    <div *ngFor="let v of alerts" class="job" [class.sel]="sel?.alert.id===v.alert.id">
      <div class="row"><span><b>Alert #{{v.alert.id}}</b> · Txn #{{v.alert.transaction.id}} · ₹{{v.alert.transaction.amount}} · {{v.alert.transaction.account.user.name}}
        <span class="chip">{{v.alert.status}}</span>
        <span class="chip" [ngClass]="lvl(v.assessment?.riskLevel)">{{v.assessment?.riskLevel}} {{v.assessment?.finalScore}}</span></span>
        <button class="sec" (click)="open(v)">Investigate</button></div>
    </div>
  </div>

  <div class="card" *ngIf="sel"><h3>Alert #{{sel.alert.id}} details</h3>
    <p>₹{{sel.alert.transaction.amount}} · {{sel.alert.transaction.category}} · {{sel.alert.transaction.location}} · {{sel.alert.transaction.createdAt | date:'medium'}}
      · account {{sel.alert.transaction.account.accountNumber}} (home: {{sel.alert.transaction.account.homeCity}})</p>
    <div *ngIf="detail?.assessments?.length"><b>Risk assessment</b>
      <p>Rule score: {{detail.assessments[0].ruleScore}} · ML score: {{detail.assessments[0].mlScore ?? 'n/a'}} · Final: <b>{{detail.assessments[0].finalScore}}</b> ({{detail.assessments[0].modelUsed}})</p>
      <ul><li *ngFor="let r of reasons()">{{r}}</li></ul></div>
    <div *ngIf="detail?.features"><b>Features</b>
      <p class="muted">avg amount ₹{{detail.features.avgAmount | number:'1.0-0'}} · ratio {{detail.features.amountRatio | number:'1.1-1'}}x · {{detail.features.txnCount10m}} txns/10min · {{detail.features.failedAttempts30m}} failed/30min · location anomaly: {{detail.features.locationAnomaly}}</p></div>

    <b>Status</b>
    <div class="row"><select [(ngModel)]="newStatus"><option *ngFor="let s of statuses">{{s}}</option></select><button (click)="setStatus()">Update status</button></div>

    <div *ngIf="api.role==='ANALYST'"><b>Add investigation note</b>
      <textarea placeholder="Findings, customer contact, evidence..." [(ngModel)]="note"></textarea>
      <select [(ngModel)]="outcome"><option value="">No outcome yet (mark as under review)</option><option>CONFIRMED_FRAUD</option><option>FALSE_POSITIVE</option></select>
      <button (click)="addNote()">Save investigation</button></div>

    <b>Investigation history</b>
    <p class="muted" *ngIf="!sel.investigations.length">None yet.</p>
    <div *ngFor="let i of sel.investigations" class="job">{{i.createdAt | date:'short'}} · {{i.analyst?.name}} <span class="chip" *ngIf="i.outcome">{{i.outcome}}</span><br>{{i.notes}}</div>
    <p class="ok">{{msg}}</p><p class="err">{{err}}</p>
  </div>`
})
export class MonitorComponent implements OnInit {
  statuses = ['OPEN', 'UNDER_REVIEW', 'CONFIRMED_FRAUD', 'FALSE_POSITIVE', 'CLOSED'];
  alerts: any[] = []; sel: any; detail: any; status = ''; newStatus = 'UNDER_REVIEW'; note = ''; outcome = ''; msg = ''; err = '';
  constructor(public api: ApiService) {}
  ngOnInit() { this.load(); }
  lvl(l: string) { return { bad: l === 'HIGH' || l === 'CRITICAL', warn: l === 'MEDIUM', good: l === 'LOW' }; }
  reasons() { return (this.detail?.assessments?.[0]?.reasons || '').split('\n'); }
  load() { this.api.get('/fraud/alerts', { status: this.status }).subscribe(a => { this.alerts = a; if (this.sel) this.sel = a.find((x: any) => x.alert.id === this.sel.alert.id) || null; }); }
  open(v: any) {
    this.sel = v; this.newStatus = v.alert.status; this.msg = ''; this.err = '';
    this.api.get(`/transactions/${v.alert.transaction.id}`).subscribe(d => this.detail = d);
  }
  setStatus() {
    this.msg = ''; this.err = '';
    this.api.put(`/fraud/alerts/${this.sel.alert.id}/status`, { status: this.newStatus }).subscribe({ next: () => { this.msg = 'Status updated'; this.load(); }, error: e => this.err = this.api.err(e) });
  }
  addNote() {
    this.msg = ''; this.err = '';
    this.api.post('/investigations', { alertId: this.sel.alert.id, notes: this.note, outcome: this.outcome }).subscribe({
      next: () => { this.msg = 'Investigation saved'; this.note = ''; this.outcome = ''; this.load(); }, error: e => this.err = this.api.err(e) });
  }
}
